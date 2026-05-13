package repository;

import exceptions.OrderNotFoundException;
import models.Order;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryOrderRepository implements OrderRepository {

    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    @Override
    public void save(Order order) {
        orders.put(order.getOrderId(), order);
    }

    @Override
    public Order findById(String orderId) {
        Order order = orders.get(orderId);
        if (order == null)
            throw new OrderNotFoundException("Order not found: " + orderId);
        return order;
    }
}
