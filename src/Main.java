import constants.AppConstants;
import dtos.RestaurantAddingRequest;
import models.Order;
import repository.InMemoryOrderRepository;
import repository.InMemoryRestaurantRepository;
import services.OrderService;
import services.RestaurantService;
import utils.Helper;

import java.util.*;

public class Main {

    public static void main(String[] args) {

        InMemoryRestaurantRepository restaurantRepo = new InMemoryRestaurantRepository();
        InMemoryOrderRepository orderRepo = new InMemoryOrderRepository();
        RestaurantService restaurantService = new RestaurantService(restaurantRepo);
        OrderService orderService = new OrderService(restaurantRepo, orderRepo);

        // add restaurants
        Helper.printSection("Onboarding Restaurants");

        restaurantService.addRestaurant(new RestaurantAddingRequest(
                "A2B",
                Map.of("Idly", 40.0, "Vada", 30.0, "Paper Plain Dosa", 50.0),
                4, 4));

        restaurantService.addRestaurant(new RestaurantAddingRequest(
                "Rasaganga",
                Map.of("Idly", 45.0, "Set Dosa", 60.0, "Poori", 25.0),
                6, 3));

        restaurantService.addRestaurant(new RestaurantAddingRequest(
                "Eat Fit",
                Map.of("Idly", 30.0, "Vada", 40.0),
                2, 5));

        // place some orders
        Helper.printSection("Placing Orders");

        // Idly → Eat Fit (cheapest at 30), Poori → Rasaganga (only option)
        Order order1 = orderService.placeOrder(
                List.of("Idly", "Poori"),
                AppConstants.LOWEST_PRICE_STRATEGY);

        // Idly → Eat Fit (still has 1 slot), Vada → A2B (30 < 40)
        Order order2 = orderService.placeOrder(
                List.of("Idly", "Vada"),
                AppConstants.LOWEST_PRICE_STRATEGY);

        // check stats — Eat Fit should be 0, A2B=3, Rasaganga=5
        Helper.printSection("System Stats");
        restaurantService.printSystemStats();

        // Eat Fit is full now, so Idly should go to A2B
        Order order3 = orderService.placeOrder(
                List.of("Idly"),
                AppConstants.LOWEST_PRICE_STRATEGY);

        // fulfil order1 and order2 — capacity should be restored
        Helper.printSection("Fulfilling Orders");

        orderService.fulfillOrder(order1.getOrderId());
        orderService.fulfillOrder(order2.getOrderId());

        // Eat Fit capacity is back, should win for Idly again
        Helper.printSection("Order after fulfillment");

        restaurantService.printSystemStats();

        Order order4 = orderService.placeOrder(
                List.of("Idly", "Idly"),
                AppConstants.LOWEST_PRICE_STRATEGY);

        restaurantService.printSystemStats();

        // update menu and place order for new item
        Helper.printSection("Menu Updates");

        restaurantService.updateMenu("Eat Fit", Map.of("Pongal", 35.0, "Idly", 28.0));
        restaurantService.removeMenuItem("A2B", "Paper Plain Dosa");

        System.out.println("Eat Fit menu: " + restaurantRepo.findByName("Eat Fit").getMenu().getItems().keySet());
        System.out.println("A2B menu: " + restaurantRepo.findByName("A2B").getMenu().getItems().keySet());

        Order order5 = orderService.placeOrder(List.of("Pongal"), AppConstants.LOWEST_PRICE_STRATEGY);

        // try highest rating strategy
        Helper.printSection("Highest Rating Strategy");

        orderService.fulfillOrder(order4.getOrderId());
        orderService.fulfillOrder(order5.getOrderId());

       // Vada: A2B=30 (rating=4), Eat Fit=40 (rating=5)
       // lowest price would pick A2B, but highest rating should pick Eat Fit
        Order order6 = orderService.placeOrder(List.of("Vada"), AppConstants.HIGHEST_RATING_STRATEGY);
        System.out.println("Expected Eat Fit (rating=5), got: " + order6.getOrderItems());
        orderService.fulfillOrder(order6.getOrderId());

        // validation checks
        Helper.printSection("Validation Checks");

        Helper.runTest("Empty item list",
                () -> orderService.placeOrder(Collections.emptyList(), AppConstants.LOWEST_PRICE_STRATEGY));

        Helper.runTest("Blank item name",
                () -> orderService.placeOrder(Arrays.asList("  "), AppConstants.LOWEST_PRICE_STRATEGY));

        Helper.runTest("Unknown strategy",
                () -> orderService.placeOrder(List.of("Idly"), "random_strategy"));

        Helper.runTest("Duplicate restaurant",
                () -> restaurantService.addRestaurant(new RestaurantAddingRequest(
                        "A2B", Map.of("Idly", 30.0), 2)));

        Helper.runTest("Negative price",
                () -> restaurantService.addRestaurant(new RestaurantAddingRequest(
                        "BadResto", Map.of("Item", -10.0), 2)));

        Helper.runTest("Item not available anywhere",
                () -> orderService.placeOrder(List.of("Biryani"), AppConstants.LOWEST_PRICE_STRATEGY));
    }
}