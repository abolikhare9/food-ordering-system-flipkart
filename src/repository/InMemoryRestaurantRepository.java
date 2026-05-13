package repository;

import exceptions.DuplicateRestaurantException;
import exceptions.RestaurantNotFoundException;
import models.Restaurant;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryRestaurantRepository implements RestaurantRepository{

    private final Map<String, Restaurant> byId   = new ConcurrentHashMap<>();
    private final Map<String, Restaurant> byName = new ConcurrentHashMap<>();

    @Override
    public void save(Restaurant restaurant) {
        if (byName.containsKey(restaurant.getName())) {
            throw new DuplicateRestaurantException(
                    "Restaurant already exists: " + restaurant.getName());
        }
        byId.put(restaurant.getId(), restaurant);
        byName.put(restaurant.getName(), restaurant);
    }

    @Override
    public Restaurant findById(String id) {
        Restaurant r = byId.get(id);
        if (r == null)
            throw new RestaurantNotFoundException("No restaurant found with id: " + id);
        return r;
    }
    @Override
    public Restaurant findByName(String name) {
        Restaurant r = byName.get(name);
        if (r == null)
            throw new RestaurantNotFoundException("No restaurant found with name: " + name);
        return r;
    }
    @Override
    public List<Restaurant> findAll() {
        return new ArrayList<>(byId.values());
    }
}
