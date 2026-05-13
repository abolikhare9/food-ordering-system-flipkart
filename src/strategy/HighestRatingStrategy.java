package strategy;

import models.Restaurant;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;


public class HighestRatingStrategy implements RestaurantSelectionStrategy {

    @Override
    public Optional<Restaurant> selectRestaurant(String itemName, List<Restaurant> candidates) {
        return candidates.stream()
                .filter(r -> r.hasItem(itemName) && r.getAvailableCapacity() > 0)
                .max(Comparator.comparingInt(Restaurant::getRating)
                        .thenComparing(Comparator.comparingDouble(
                                (Restaurant r) -> r.getPrice(itemName)).reversed()));
    }
}
