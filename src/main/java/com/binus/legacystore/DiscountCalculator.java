package com.binus.legacystore;

/**
 * Calculates customer-tier discounts and coupon discounts for an order subtotal.
 */
public class DiscountCalculator {

    /** Calculates the tier-based discount granted to a customer for the given subtotal. */
    public double calculateCustomerDiscount(Customer customer, double subtotal) {
        double discount = 0;
        if (customer.getCustomerType() == 1) {
            discount = 0;
        } else if (customer.getCustomerType() == 2) {
            discount = subtotal * 0.05;
        } else if (customer.getCustomerType() == 3) {
            discount = subtotal * 0.10;
            if (subtotal > 1000000) {
                discount = subtotal * 0.15;
            }
        } else if (customer.getCustomerType() == 4) {
            discount = subtotal * 0.08;
            if (subtotal > 5000000) {
                discount = subtotal * 0.12;
            }
        }
        return discount;
    }

    /** Calculates promotional coupon discount based on coupon code and customer eligibility. */
    public double calculateCouponDiscount(String couponCode, double subtotal, Customer customer) {
        if (couponCode == null || couponCode.isEmpty()) return 0;

        if (couponCode.equals("DISKON10")) {
            return subtotal * 0.10;
        } else if (couponCode.equals("DISKON20")) {
            return subtotal * 0.20;
        } else if (couponCode.equals("FREESHIP")) {
            return 0;
        } else if (couponCode.equals("NEWUSER")) {
            if (customer.getYearJoined() == java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)) {
                return subtotal * 0.15;
            }
            return 0;
        } else if (couponCode.equals("VIPONLY")) {
            if (customer.getCustomerType() == 3) {
                return subtotal * 0.25;
            }
            return 0;
        } else if (couponCode.equals("CORPORATE5")) {
            if (customer.getCustomerType() == 4) {
                return subtotal * 0.05;
            }
            return 0;
        }
        return 0;
    }

    /** Combines customer-tier discount and coupon discount for an order. */
    public double calculateTotalDiscount(Customer customer, double subtotal, String couponCode) {
        return calculateCustomerDiscount(customer, subtotal)
             + calculateCouponDiscount(couponCode, subtotal, customer);
    }

    /** Checks whether the given coupon code is recognized by the store. */
    public boolean isCouponValid(String couponCode) {
        if (couponCode == null) return false;
        return couponCode.equals("DISKON10") || couponCode.equals("DISKON20")
            || couponCode.equals("FREESHIP") || couponCode.equals("NEWUSER")
            || couponCode.equals("VIPONLY") || couponCode.equals("CORPORATE5");
    }
}
