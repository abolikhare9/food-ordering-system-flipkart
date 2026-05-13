package strategy;

import constants.AppConstants;
import exceptions.InvalidInputException;

public class StrategyFactory {

    private StrategyFactory() {}

    public static RestaurantSelectionStrategy getStrategy(String strategyType) {
        if (strategyType == null || strategyType.isBlank())
            throw new InvalidInputException("Strategy type must not be blank.");

        switch (strategyType) {
            case AppConstants.LOWEST_PRICE_STRATEGY:
                return new LowestPriceStrategy();
            case AppConstants.HIGHEST_RATING_STRATEGY:
                return new HighestRatingStrategy();
            default:
                throw new InvalidInputException("Unknown strategy type: '" + strategyType + "'");
        }
    }
}
