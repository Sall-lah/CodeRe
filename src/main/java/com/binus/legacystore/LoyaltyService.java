package com.binus.legacystore;

/**
 * Centralizes loyalty points earning, double-points promotions, redemption validation,
 * and cancellation reversal rules so OrderManager stays focused on orchestration.
 */
public class LoyaltyService {

    /** Base spend unit (Rp 10,000) used to calculate earned loyalty points. */
    public static final double EARNING_UNIT_IDR = 10_000.0;

    /** Block size for point redemption (100 points = Rp 10,000). */
    public static final int REDEMPTION_POINT_BLOCK = 100;

    /** Discount value in IDR granted per {@link #REDEMPTION_POINT_BLOCK} redeemed. */
    public static final double REDEMPTION_BLOCK_VALUE_IDR = 10_000.0;

    /** Maximum fraction of order subtotal that may be covered by redeemed points (50%). */
    public static final double MAX_REDEMPTION_SUBTOTAL_RATIO = 0.50;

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

    /**
     * Calculates the maximum points redeemable on an order (50% of subtotal rounded down to the
     * nearest 100-point block).
     */
    public int calculateMaxRedeemablePoints(double subtotal) {
        if (subtotal <= 0) {
            return 0;
        }
        double maxDiscountIdr = subtotal * MAX_REDEMPTION_SUBTOTAL_RATIO;
        int blocks = (int) Math.floor(maxDiscountIdr / REDEMPTION_BLOCK_VALUE_IDR);
        return blocks * REDEMPTION_POINT_BLOCK;
    }

    /** Validates that requested points are non-negative, in 100-point blocks, within balance, and within cap. */
    public boolean isValidRedemption(Customer customer, double subtotal, int pointsToRedeem) {
        if (pointsToRedeem == 0) {
            return true;
        }
        if (pointsToRedeem < 0 || pointsToRedeem % REDEMPTION_POINT_BLOCK != 0) {
            return false;
        }
        if (pointsToRedeem > customer.getLoyaltyPoints()) {
            return false;
        }
        return pointsToRedeem <= calculateMaxRedeemablePoints(subtotal);
    }

    /** Converts validated redeemed points into an IDR discount (100 points = Rp 10,000). */
    public double calculateRedemptionDiscount(int pointsToRedeem) {
        if (pointsToRedeem <= 0) {
            return 0;
        }
        return (pointsToRedeem / REDEMPTION_POINT_BLOCK) * REDEMPTION_BLOCK_VALUE_IDR;
    }

    /** Deducts redeemed points from the customer's account and records them on the order. */
    public void deductRedeemedPoints(Customer customer, Order order, int pointsToRedeem) {
        if (pointsToRedeem > 0) {
            customer.getLoyaltyAccount().deductRedeemedPoints(pointsToRedeem);
            order.setPointsRedeemed(pointsToRedeem);
        }
    }

    /** Restores previously deducted points when payment fails before order completion. */
    public void restoreRedeemedPoints(Customer customer, Order order) {
        int redeemed = order.getPointsRedeemed();
        if (redeemed > 0) {
            customer.getLoyaltyAccount().restoreRedeemedPoints(redeemed);
            order.setPointsRedeemed(0);
        }
    }

    /** Awards earned points to the customer's account and records them on the order. */
    public int awardPointsForOrder(Customer customer, Order order) {
        int earned = calculatePointsEarned(customer, order.getSubtotal());
        customer.getLoyaltyAccount().addEarnedPoints(earned);
        order.setPointsEarned(earned);
        return earned;
    }

    /**
     * Reverses loyalty points when an order is cancelled: revokes earned points
     * and restores redeemed points (FR-7).
     */
    public void reversePointsForCancellation(Customer customer, Order order) {
        customer.getLoyaltyAccount().revokeEarnedPoints(order.getPointsEarned());
        customer.getLoyaltyAccount().restoreRedeemedPoints(order.getPointsRedeemed());
    }
}
