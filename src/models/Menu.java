package models;

import exceptions.InvalidInputException;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Menu {

    private final Map<String, MenuItem> menuItemsByNameMap = new HashMap<>();


    public void addOrUpdateMenuItem(String name, double price) {
        if (menuItemsByNameMap.containsKey(name)) {
            menuItemsByNameMap.get(name).setPrice(price);
        } else {
            MenuItem item = new MenuItem(name, price);
            menuItemsByNameMap.put(name, item);
        }
    }

    public Map<String, MenuItem> getItems() {
        return Collections.unmodifiableMap(menuItemsByNameMap);
    }

    public void removeMenuItem(String name) {
        if (!menuItemsByNameMap.containsKey(name))
            throw new InvalidInputException("Item '" + name + "' not found in the menu.");
        menuItemsByNameMap.remove(name);
    }

    public boolean hasMenuItem(String name)  { return menuItemsByNameMap.containsKey(name); }

    public double getItemPriceByName(String name) {
        MenuItem item = menuItemsByNameMap.get(name);
        if (item == null)
            throw new InvalidInputException("Item '" + name + "' not found in menu.");
        return item.getPrice();
    }

    public MenuItem getMenuItemByName(String name) { return menuItemsByNameMap.get(name); }
}