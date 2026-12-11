package com.binus.legacystore;

/**
 * Polymorphic Strategy enum encapsulating shipping rates, minimum fees, and delivery times
 * so shipping rules do not rely on repeated string conditionals.
 */
public enum ShippingMethod {

    REGULAR(5_000, 15_000, 5),
    EXPRESS(10_000, 25_000, 2),
    OVERNIGHT(20_000, 50_000, 1),
    PICKUP(0, 0, 0);

    private final double ratePerKg;
    private final double minimumCost;
    private final int estimatedDeliveryDays;

    ShippingMethod(double ratePerKg, double minimumCost, int estimatedDeliveryDays) {
        this.ratePerKg = ratePerKg;
        this.minimumCost = minimumCost;
        this.estimatedDeliveryDays = estimatedDeliveryDays;
    }

    /** Calculates shipping cost while enforcing this method's minimum fee floor. */
    public double calculateCost(double totalWeight) {
        double computed = totalWeight * ratePerKg;
        return Math.max(computed, minimumCost);
    }

    /** Returns the estimated business days required for delivery. */
    public int getEstimatedDeliveryDays() {
        return estimatedDeliveryDays;
    }

    /** Parses a shipping method code into its strategy enum, or returns null if unrecognized. */
    public static ShippingMethod fromCode(String method) {
        if (method == null) {
            return null;
        }
        for (ShippingMethod candidate : values()) {
            if (candidate.name().equals(method)) {
                return candidate;
            }
        }
        return null;
    }
}
