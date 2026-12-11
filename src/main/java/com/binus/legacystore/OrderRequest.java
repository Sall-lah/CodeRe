package com.binus.legacystore;

import java.util.Map;

/**
 * Parameter object grouping order creation inputs so OrderManager.createOrder does not require
 * a long parameter list and can accept new checkout options (such as loyalty points) cleanly.
 */
public class OrderRequest {

    private final int customerId;
    private final Map<Integer, Integer> productQuantities;
    private final String paymentType;
    private final String shippingMethod;
    private final String couponCode;
    private final boolean gift;
    private final String giftMessage;
    private final int pointsToRedeem;

    /** Creates an order request with zero points redeemed. */
    public OrderRequest(int customerId,
                        Map<Integer, Integer> productQuantities,
                        String paymentType,
                        String shippingMethod,
                        String couponCode,
                        boolean gift,
                        String giftMessage) {
        this(customerId, productQuantities, paymentType, shippingMethod, couponCode, gift, giftMessage, 0);
    }

    /** Creates an order request with all checkout details including optional loyalty point redemption. */
    public OrderRequest(int customerId,
                        Map<Integer, Integer> productQuantities,
                        String paymentType,
                        String shippingMethod,
                        String couponCode,
                        boolean gift,
                        String giftMessage,
                        int pointsToRedeem) {
        this.customerId = customerId;
        this.productQuantities = productQuantities;
        this.paymentType = paymentType;
        this.shippingMethod = shippingMethod;
        this.couponCode = couponCode;
        this.gift = gift;
        this.giftMessage = giftMessage;
        this.pointsToRedeem = pointsToRedeem;
    }

    /** Returns the customer ID placing the order. */
    public int getCustomerId() {
        return customerId;
    }

    /** Returns the map of product ID to requested quantity. */
    public Map<Integer, Integer> getProductQuantities() {
        return productQuantities;
    }

    /** Returns the chosen payment type code. */
    public String getPaymentType() {
        return paymentType;
    }

    /** Returns the chosen shipping method code. */
    public String getShippingMethod() {
        return shippingMethod;
    }

    /** Returns the optional coupon code, or null if none was supplied. */
    public String getCouponCode() {
        return couponCode;
    }

    /** Returns whether the order should be marked as a gift. */
    public boolean isGift() {
        return gift;
    }

    /** Returns the optional gift message. */
    public String getGiftMessage() {
        return giftMessage;
    }

    /** Returns the number of loyalty points requested for redemption on this order. */
    public int getPointsToRedeem() {
        return pointsToRedeem;
    }
}
