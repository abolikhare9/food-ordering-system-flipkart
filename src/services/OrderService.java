package services;

import constants.AppConstants;
import enums.ItemStatus;
import enums.OrderStatus;
import exceptions.InvalidInputException;
import exceptions.OrderNotFulfilledException;
import models.Order;
import models.OrderItem;
import models.Restaurant;
import repository.InMemoryOrderRepository;
import repository.InMemoryRestaurantRepository;
import strategy.RestaurantSelectionStrategy;
import strategy.StrategyFactory;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class OrderService {

    private final InMemoryRestaurantRepository inMemoryRestaurantRepository;
    private final InMemoryOrderRepository inMemoryOrderRepository;
    private final AtomicInteger orderCounter = new AtomicInteger(0);

    public OrderService(InMemoryRestaurantRepository inMemoryRestaurantRepository, InMemoryOrderRepository inMemoryOrderRepository) {
        this.inMemoryRestaurantRepository = inMemoryRestaurantRepository;
        this.inMemoryOrderRepository = inMemoryOrderRepository;
    }

    public Order placeOrder(List<String> itemNames, String strategyType) {
        validateOrderRequest(itemNames);

        RestaurantSelectionStrategy strategy = StrategyFactory.getStrategy(strategyType);
        List<Restaurant> allRestaurants = inMemoryRestaurantRepository.findAll();

        Map<String, Restaurant> itemToRestaurant = selectRestaurantsForItems(itemNames, strategy, allRestaurants);
        Map<String, List<String>> restaurantToItems = groupItemsByRestaurant(itemToRestaurant);
        List<Restaurant> toLock = getSortedRestaurantsToLock(restaurantToItems);

        toLock.forEach(r -> r.getCapacityLock().lock());

        try {
            verifyCapacity(toLock, restaurantToItems);
            reserveCapacity(toLock, restaurantToItems);
            Order order = buildAndSaveOrder(itemToRestaurant);
            printOrderSummary(order);
            return order;
        } finally {
            for (int i = toLock.size() - 1; i >= 0; i--) {
                toLock.get(i).getCapacityLock().unlock();
            }
        }
    }

    public void fulfillOrder(String orderId) {
        if (orderId == null || orderId.isBlank())
            throw new InvalidInputException("Order ID cannot be blank.");

        Order order = inMemoryOrderRepository.findById(orderId);

        if (order.getStatus() == OrderStatus.FULFILLED) {
            System.out.println(orderId + " is already fulfilled.");
            return;
        }

        releaseCapacityForOrder(order);
        order.setStatus(OrderStatus.FULFILLED);
        System.out.println(orderId + " fulfilled.");
    }

    private void validateOrderRequest(List<String> itemNames) {
        if (itemNames == null || itemNames.isEmpty())
            throw new InvalidInputException("Order must contain at least one item.");
        for (String item : itemNames) {
            if (item == null || item.isBlank())
                throw new InvalidInputException("Item name cannot be blank.");
        }
    }

    private Map<String, Restaurant> selectRestaurantsForItems(List<String> itemNames,
                                                              RestaurantSelectionStrategy strategy,
                                                              List<Restaurant> allRestaurants) {
        Map<String, Restaurant> itemToRestaurant = new LinkedHashMap<>();
        List<String> unresolvableItems = new ArrayList<>();

        for (String itemName : itemNames) {
            Optional<Restaurant> selected = strategy.selectRestaurant(itemName, allRestaurants);
            if (selected.isPresent()) {
                itemToRestaurant.put(itemName, selected.get());

            } else {
                unresolvableItems.add(itemName);
            }


        }

        for(Map.Entry<String, Restaurant> entry: itemToRestaurant.entrySet()){
            System.out.println()
        }

        if (!unresolvableItems.isEmpty())
            throw new OrderNotFulfilledException("Cannot fulfil item(s) " + unresolvableItems +
                    " — no restaurant has the item with available capacity.");

        return itemToRestaurant;
    }

    private Map<String, List<String>> groupItemsByRestaurant(Map<String, Restaurant> itemToRestaurant) {
        Map<String, List<String>> restaurantToItems = new LinkedHashMap<>();
        for (Map.Entry<String, Restaurant> entry : itemToRestaurant.entrySet()) {
            restaurantToItems
                    .computeIfAbsent(entry.getValue().getId(), k -> new ArrayList<>())
                    .add(entry.getKey());
        }
        return restaurantToItems;
    }

    private List<Restaurant> getSortedRestaurantsToLock(Map<String, List<String>> restaurantToItems) {
        return restaurantToItems.keySet().stream()
                .map(inMemoryRestaurantRepository::findById)
                .sorted(Comparator.comparing(Restaurant::getId))
                .collect(Collectors.toList());
    }

    private void verifyCapacity(List<Restaurant> toLock, Map<String, List<String>> restaurantToItems) {
        for (Restaurant r : toLock) {
            int needed = restaurantToItems.get(r.getId()).size();
            if (r.getAvailableCapacity() < needed)
                throw new OrderNotFulfilledException("'" + r.getName() + "' no longer has sufficient capacity. " +
                        "Needed: " + needed + ", Available: " + r.getAvailableCapacity());
        }
    }

    private void reserveCapacity(List<Restaurant> toLock, Map<String, List<String>> restaurantToItems) {
        for (Restaurant r : toLock) {
            int needed = restaurantToItems.get(r.getId()).size();
            r.decrementCapacityUnderLock(needed);
        }
    }

    private Order buildAndSaveOrder(Map<String, Restaurant> itemToRestaurant) {
        List<OrderItem> orderItems = new ArrayList<>();
        for (Map.Entry<String, Restaurant> entry : itemToRestaurant.entrySet()) {
            String itemName = entry.getKey();
            Restaurant restaurant = entry.getValue();
            orderItems.add(new OrderItem(itemName, restaurant.getId(),
                    restaurant.getName(), restaurant.getPrice(itemName)));
        }

        String orderId = AppConstants.ORDER_ID_PREFIX + orderCounter.incrementAndGet();
        Order order = new Order(orderId, orderItems);
        order.setStatus(OrderStatus.PROCESSING);
        inMemoryOrderRepository.save(order);
        return order;
    }

    private void printOrderSummary(Order order) {
        Set<String> restaurantNames = new LinkedHashSet<>();
        order.getOrderItems().forEach(oi -> restaurantNames.add(oi.getRestaurantName()));
        System.out.println(order.getOrderId() + " placed | Ordered from: " + String.join(" & ", restaurantNames));
    }

    private void releaseCapacityForOrder(Order order) {
        Map<String, Integer> restaurantItemCount = new HashMap<>();
        for (OrderItem item : order.getOrderItems()) {
            restaurantItemCount.merge(item.getRestaurantId(), 1, Integer::sum);
            item.setStatus(ItemStatus.FULFILLED);
        }

        restaurantItemCount.forEach((restaurantId, count) -> {
            Restaurant r = inMemoryRestaurantRepository.findById(restaurantId);
            r.releaseCapacity(count);
            System.out.println("Capacity released for " + r.getName() + " +" + count);
        });
    }
}