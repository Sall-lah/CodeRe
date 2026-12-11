package com.binus.legacystore;

import java.util.Calendar;

/**
 * Calculates customer-tier discounts (via {@link CustomerType} strategy) and coupon discounts.
 */
public class DiscountCalculator {

    private static final double COUPON_DISKON10_RATE = 0.10;
    private static final double COUPON_DISKON20_RATE = 0.20;
    private static final double COUPON_NEWUSER_RATE = 0.15;
    private static final double COUPON_VIPONLY_RATE = 0.25;
    private static final double COUPON_CORPORATE5_RATE = 0.05;

    /** Delegates tier-based discount computation to the customer's {@link CustomerType} strategy. */
    public double calculateCustomerDiscount(Customer customer, double subtotal) {
        CustomerType type = customer.getCustomerTypeEnum();
        return type != null ? type.calculateDiscount(subtotal) : 0;
    }

    /** Calculates promotional coupon discount based on coupon code and customer eligibility. */
    public double calculateCouponDiscount(String couponCode, double subtotal, Customer customer) {
        if (couponCode == null || couponCode.isEmpty()) {
            return 0;
        }
        CustomerType type = customer.getCustomerTypeEnum();
        switch (couponCode) {
            case "DISKON10":
                return subtotal * COUPON_DISKON10_RATE;
            case "DISKON20":
                return subtotal * COUPON_DISKON20_RATE;
            case "FREESHIP":
                return 0;
            case "NEWUSER":
                int currentYear = Calendar.getInstance().get(Calendar.YEAR);
                return customer.getYearJoined() == currentYear ? subtotal * COUPON_NEWUSER_RATE : 0;
            case "VIPONLY":
                return type == CustomerType.VIP ? subtotal * COUPON_VIPONLY_RATE : 0;
            case "CORPORATE5":
                return type == CustomerType.CORPORATE ? subtotal * COUPON_CORPORATE5_RATE : 0;
            default:
                return 0;
        }
    }

    /** Combines customer-tier discount and coupon discount for an order. */
    public double calculateTotalDiscount(Customer customer, double subtotal, String couponCode) {
        return calculateCustomerDiscount(customer, subtotal)
             + calculateCouponDiscount(couponCode, subtotal, customer);
    }

    /** Combines customer-tier discount, coupon discount, and loyalty redemption discount (FR-5). */
    public double calculateTotalDiscount(Customer customer, double subtotal, String couponCode, double redemptionDiscount) {
        return calculateTotalDiscount(customer, subtotal, couponCode) + Math.max(0, redemptionDiscount);
    }

    /** Checks whether the given coupon code is recognized by the store. */
    public boolean isCouponValid(String couponCode) {
        if (couponCode == null) {
            return false;
        }
        return couponCode.equals("DISKON10") || couponCode.equals("DISKON20")
            || couponCode.equals("FREESHIP") || couponCode.equals("NEWUSER")
            || couponCode.equals("VIPONLY") || couponCode.equals("CORPORATE5");
    }
}
