package repository;


import models.Restaurant;
import java.util.List;

public interface RestaurantRepository {
    void save(Restaurant restaurant);
    Restaurant findById(String id);
    Restaurant findByName(String name);
    List<Restaurant> findAll();
}