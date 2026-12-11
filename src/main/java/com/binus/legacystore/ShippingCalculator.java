package com.binus.legacystore;

/**
 * Calculates shipping costs and delivery time estimates by shipping method and weight.
 */
public class ShippingCalculator {

    /** Calculates shipping fee based on delivery method and total package weight in kg. */
    public double calculateShipping(String method, double totalWeight) {
        double cost = 0;
        if (method.equals("REGULAR")) {
            cost = totalWeight * 5000;
            if (cost < 15000) cost = 15000;
        } else if (method.equals("EXPRESS")) {
            cost = totalWeight * 10000;
            if (cost < 25000) cost = 25000;
        } else if (method.equals("OVERNIGHT")) {
            cost = totalWeight * 20000;
            if (cost < 50000) cost = 50000;
        } else if (method.equals("PICKUP")) {
            cost = 0;
        } else {
            cost = totalWeight * 5000;
        }
        return cost;
    }

    /** Computes total order weight from the product catalog and calculates shipping cost. */
    public double calculateShippingForOrder(Order order, java.util.List<Product> productCatalog) {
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

    /** Returns the estimated delivery time in business days for the given method. */
    public int getEstimatedDeliveryDays(String method) {
        if (method.equals("REGULAR")) return 5;
        if (method.equals("EXPRESS")) return 2;
        if (method.equals("OVERNIGHT")) return 1;
        if (method.equals("PICKUP")) return 0;
        return 7;
    }
}
