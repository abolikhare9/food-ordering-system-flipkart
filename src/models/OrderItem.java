package models;

import enums.ItemStatus;

public class OrderItem {

    private final String itemName;
    private final String restaurantId;
    private final String restaurantName;
    private final double price;
    private ItemStatus status;

    public OrderItem(String itemName, String restaurantId, String restaurantName, double price) {
        this.itemName       = itemName;
        this.restaurantId   = restaurantId;
        this.restaurantName = restaurantName;
        this.price          = price;
        this.status         = ItemStatus.PENDING;
    }

    public String     getItemName()       { return itemName; }
    public String     getRestaurantId()   { return restaurantId; }
    public String     getRestaurantName() { return restaurantName; }
    public double     getPrice()          { return price; }
    public ItemStatus getStatus()         { return status; }
    public void       setStatus(ItemStatus status) { this.status = status; }

    @Override
    public String toString() {
        return itemName + " from " + restaurantName + " @ Rs." + price + " [" + status + "]";
    }
}

