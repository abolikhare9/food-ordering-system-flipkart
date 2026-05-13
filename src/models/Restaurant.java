package models;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;


public class Restaurant {

    private final String id;
    private final String name;
    private final Menu menu;
    private final int maxCapacity;
    private volatile int availableCapacity;
    private final ReentrantLock capacityLock;
    private int rating;


    public Restaurant(String name, Menu menu, int maxCapacity, int rating) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Restaurant name cannot be blank.");
        if (maxCapacity <= 0) throw new IllegalArgumentException("Capacity must be positive.");
        if (menu == null) throw new IllegalArgumentException("Menu cannot be null.");

        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.name = name;
        this.menu = menu;
        this.maxCapacity = maxCapacity;
        this.availableCapacity = maxCapacity;
        this.capacityLock = new ReentrantLock(true);
        this.rating = rating;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Menu getMenu() {
        return menu;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public int getAvailableCapacity() {
        return availableCapacity;
    }

    public int getRating() {
        return rating;
    }

    public ReentrantLock getCapacityLock() {
        return capacityLock;
    }

    public boolean hasItem(String itemName) {
        return menu.hasMenuItem(itemName);
    }

    public double getPrice(String itemName) {
        return menu.getItemPriceByName(itemName);
    }

    public boolean tryReserveCapacity(int count) {
        capacityLock.lock();
        try {
            if (availableCapacity >= count) {
                availableCapacity -= count;
                return true;
            }
            return false;
        } finally {
            capacityLock.unlock();
        }
    }

    public void decrementCapacityUnderLock(int count) {
        availableCapacity -= count;
    }

    public void releaseCapacity(int count) {
        capacityLock.lock();
        try {
            availableCapacity += count;
            if (availableCapacity > maxCapacity) availableCapacity = maxCapacity;
        } finally {
            capacityLock.unlock();
        }
    }


    @Override
    public String toString() {
        return String.format("Restaurant{name = '%s', available_capacity = %d, max_capacity= %d, rating = %d}",
                name, availableCapacity, maxCapacity, rating);
    }

}