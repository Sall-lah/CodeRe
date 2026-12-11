package com.binus.legacystore;

/**
 * Centralizes loyalty points earning, double-points promotions, redemption validation,
 * and cancellation reversal rules so OrderManager stays focused on orchestration.
 */
public class LoyaltyService {

    /** Base spend unit (Rp 10,000) used to calculate earned loyalty points. */
    public static final double EARNING_UNIT_IDR = 10_000.0;

    /** Multiplier applied when the global double-points promotion is enabled. */
    private static final double DOUBLE_POINTS_MULTIPLIER = 2.0;

    private boolean doublePointsEnabled;

    /** Enables or disables the global double-points promotion (FR-3). */
    public void setDoublePointsEnabled(boolean enabled) {
        this.doublePointsEnabled = enabled;
    }

    /** Returns whether the global double-points promotion is currently active. */
    public boolean isDoublePointsEnabled() {
        return doublePointsEnabled;
    }

    /**
     * Computes loyalty points earned on a paid order subtotal using the customer's tier rate,
     * applying floor rounding as required by the specification.
     */
    public int calculatePointsEarned(Customer customer, double subtotal) {
        CustomerType type = customer.getCustomerTypeEnum();
        if (type == null || subtotal <= 0) {
            return 0;
        }
        double multiplier = doublePointsEnabled ? DOUBLE_POINTS_MULTIPLIER : 1.0;
        return (int) Math.floor((subtotal / EARNING_UNIT_IDR) * type.getLoyaltyPointsRate() * multiplier);
    }

    /** Awards earned points to the customer's account and records them on the order. */
    public int awardPointsForOrder(Customer customer, Order order) {
        int earned = calculatePointsEarned(customer, order.getSubtotal());
        customer.getLoyaltyAccount().addEarnedPoints(earned);
        order.setPointsEarned(earned);
        return earned;
    }
}
