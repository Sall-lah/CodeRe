package com.binus.legacystore;

import java.util.List;

/**
 * Calculates shipping costs and delivery estimates by delegating to {@link ShippingMethod} strategies.
 */
public class ShippingCalculator {

    private static final double FALLBACK_RATE_PER_KG = 5_000;
    private static final int FALLBACK_DELIVERY_DAYS = 7;

    /** Calculates shipping cost via the resolved {@link ShippingMethod} strategy. */
    public double calculateShipping(String method, double totalWeight) {
        ShippingMethod strategy = ShippingMethod.fromCode(method);
        if (strategy != null) {
            return strategy.calculateCost(totalWeight);
        }
        return totalWeight * FALLBACK_RATE_PER_KG;
    }

    /** Computes total order weight from the product catalog and calculates shipping cost. */
    public double calculateShippingForOrder(Order order, List<Product> productCatalog) {
        double totalWeight = 0;
        for (OrderItem item : order.getItems()) {
            for (Product p : productCatalog) {
                if (p.getProductId() == item.getProductId()) {
                    totalWeight += p.getWeight() * item.getQuantity();
                    break;
                }
            }
        }
        return calculateShipping(order.getShippingMethod(), totalWeight);
    }

    /** Returns estimated delivery days via the resolved {@link ShippingMethod} strategy. */
    public int getEstimatedDeliveryDays(String method) {
        ShippingMethod strategy = ShippingMethod.fromCode(method);
        return strategy != null ? strategy.getEstimatedDeliveryDays() : FALLBACK_DELIVERY_DAYS;
    }
}
