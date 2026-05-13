package dtos;

import java.util.Map;

public class RestaurantAddingRequest {

    private final String name;
    private final Map<String, Double> menuItems;   // itemName -> price
    private final int processingCapacity;
    private final int rating;

    public RestaurantAddingRequest(String name,
                                   Map<String, Double> menuItems,
                                   int processingCapacity,
                                   int rating) {
        this.name                = name;
        this.menuItems           = menuItems;
        this.processingCapacity  = processingCapacity;
        this.rating              = rating;
    }

    public RestaurantAddingRequest(String name,
                                   Map<String, Double> menuItems,
                                   int processingCapacity) {
        this(name, menuItems, processingCapacity, constants.AppConstants.DEFAULT_RATING);
    }

    public String              getName()               { return name; }
    public Map<String, Double> getMenuItems()          { return menuItems; }
    public int                 getProcessingCapacity() { return processingCapacity; }
    public int                 getRating()             { return rating; }
}
