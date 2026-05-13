package models;

import enums.OrderStatus;

import java.util.Collections;
import java.util.List;

public class Order {

    private final String orderId;
    private final List<OrderItem> orderItems;
    private volatile OrderStatus status;
    private final long createdAt;

    public Order(String orderId, List<OrderItem> orderItems) {
        this.orderId    = orderId;
        this.orderItems = Collections.unmodifiableList(orderItems);
        this.status     = OrderStatus.PLACED;
        this.createdAt  = System.currentTimeMillis();
    }

    public String      getOrderId()    { return orderId; }
    public List<OrderItem> getOrderItems() { return orderItems; }
    public OrderStatus getStatus()     { return status; }
    public long        getCreatedAt()  { return createdAt; }
    public void        setStatus(OrderStatus status) { this.status = status; }

    @Override
    public String toString() {
        return "Order[" + orderId + "] status=" + status + " items=" + orderItems;
    }
}

