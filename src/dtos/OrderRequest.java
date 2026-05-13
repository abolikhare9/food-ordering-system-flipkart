package dtos;

import java.util.List;

public class OrderRequest {

    private final String customerId;
    private final List<String> itemNames;
    private final String strategyType;

    public OrderRequest(String customerId, List<String> itemNames, String strategyType) {
        this.customerId   = customerId;
        this.itemNames    = itemNames;
        this.strategyType = strategyType;
    }

    public String       getCustomerId()   { return customerId; }
    public List<String> getItemNames()    { return itemNames; }
    public String       getStrategyType() { return strategyType; }
}
