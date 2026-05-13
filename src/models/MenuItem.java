package models;

import java.util.UUID;

public class MenuItem {
    private final String id;        // unique across the entire system
    private final String name;
    private double price;

    public MenuItem(String name, double price) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Menu Item name cannot be blank.");
        if (price <= 0)
            throw new IllegalArgumentException("Price must be positive. provided input: " + price);

        this.id    = UUID.randomUUID().toString();
        this.name  = name;
        this.price = price;
    }

    public String getId()    { return id; }
    public String getName()  { return name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

}
