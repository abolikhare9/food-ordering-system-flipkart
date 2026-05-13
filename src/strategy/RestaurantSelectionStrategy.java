package strategy;

import models.Restaurant;

import java.util.List;
import java.util.Optional;


public interface RestaurantSelectionStrategy {
    Optional<Restaurant> selectRestaurant(String itemName, List<Restaurant> candidates);
}
