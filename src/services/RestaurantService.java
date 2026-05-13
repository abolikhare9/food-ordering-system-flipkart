package services;

import dtos.RestaurantAddingRequest;
import exceptions.InvalidInputException;
import models.Menu;
import models.Restaurant;
import repository.InMemoryRestaurantRepository;

import java.util.List;
import java.util.Map;

public class RestaurantService {

    private final InMemoryRestaurantRepository inMemoryRestaurantRepository;

    public RestaurantService(InMemoryRestaurantRepository inMemoryRestaurantRepository) {
        this.inMemoryRestaurantRepository = inMemoryRestaurantRepository;
    }

    public Restaurant addRestaurant(RestaurantAddingRequest request) {
        validate(request);

        Menu menu = buildMenu(request.getMenuItems());
        Restaurant restaurant = new Restaurant(
                request.getName(), menu,
                request.getProcessingCapacity(), request.getRating());

        inMemoryRestaurantRepository.save(restaurant);
        System.out.println("Added " + request.getName() + " | capacity=" + request.getProcessingCapacity() + " | menu=" + request.getMenuItems().keySet());
        return restaurant;
    }

    public void updateMenu(String restaurantName, Map<String, Double> updates) {
        if (updates == null || updates.isEmpty())
            throw new InvalidInputException("Menu updates cannot be empty.");

        Restaurant restaurant = inMemoryRestaurantRepository.findByName(restaurantName);
        updates.forEach((name, price) -> restaurant.getMenu().addOrUpdateMenuItem(name, price));
    }

    public void removeMenuItem(String restaurantName, String itemName) {
        if (itemName == null || itemName.isBlank())
            throw new InvalidInputException("Item name cannot be blank.");

        Restaurant restaurant = inMemoryRestaurantRepository.findByName(restaurantName);
        restaurant.getMenu().removeMenuItem(itemName);
    }

    public void printSystemStats() {
        System.out.println("\n===== System Stats =====");
        inMemoryRestaurantRepository.findAll().stream()
                .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
                .forEach(r -> System.out.println(r.getName() + " -> " + r.getAvailableCapacity() + "/" + r.getMaxCapacity()));
        System.out.println("========================\n");
    }

    public List<Restaurant> getAllRestaurants() {
        return inMemoryRestaurantRepository.findAll();
    }

    public Restaurant getRestaurantByName(String name) {
        return inMemoryRestaurantRepository.findByName(name);
    }

    private Menu buildMenu(Map<String, Double> menuItems) {
        Menu menu = new Menu();
        menuItems.forEach(menu::addOrUpdateMenuItem);
        return menu;
    }

    private void validate(RestaurantAddingRequest req) {
        if (req.getName() == null || req.getName().isBlank())
            throw new InvalidInputException("Restaurant name cannot be blank.");
        if (req.getProcessingCapacity() <= 0)
            throw new InvalidInputException("Processing capacity must be positive.");
        if (req.getMenuItems() == null || req.getMenuItems().isEmpty())
            throw new InvalidInputException("Menu cannot be empty.");
        req.getMenuItems().forEach((name, price) -> {
            if (name == null || name.isBlank())
                throw new InvalidInputException("Item name cannot be blank.");
            if (price == null || price <= 0)
                throw new InvalidInputException("Price for '" + name + "' must be positive.");
        });
    }
}