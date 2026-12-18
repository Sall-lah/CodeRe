package com.binus.legacystore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Represents a customer order with encapsulated financial totals, delivery metadata, and status.
 */
public class Order {

    private int orderId;
    private int customerId;
    private Date orderDate;

    private final List<OrderItem> items = new ArrayList<>();

    private double subtotal;
    private double discount;
    private double shipping;
    private double tax;
    private double total;

    private String paymentType;
    private String shippingMethod;
    private String status;

    private boolean isGift;
    private String giftMessage;

    private String trackingNumber;
    private Date shippedDate;

    private String couponCode;
    private int pointsEarned;
    private int pointsRedeemed;

    /** Initializes a new order with the current timestamp and PENDING status. */
    public Order() {
        this.orderDate = new Date();
        this.status = "PENDING";
    }

    /** Returns the unique order ID. */
    public int getOrderId() {
        return orderId;
    }

    /** Sets the unique order ID assigned by OrderManager. */
    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    /** Returns the owning customer ID. */
    public int getCustomerId() {
        return customerId;
    }

    /** Sets the owning customer ID. */
    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    /** Returns the timestamp when the order was created. */
    public Date getOrderDate() {
        return orderDate;
    }

    /** Returns an unmodifiable view of line items to protect order integrity after creation. */
    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /** Appends a validated line item to the order. */
    public void addItem(OrderItem item) {
        this.items.add(item);
    }

    /** Returns the pre-discount, pre-tax merchandise subtotal. */
    public double getSubtotal() {
        return subtotal;
    }

    /** Sets the merchandise subtotal. */
    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    /** Returns the total discount applied to the order. */
    public double getDiscount() {
        return discount;
    }

    /** Sets the total discount applied to the order. */
    public void setDiscount(double discount) {
        this.discount = discount;
    }

    /** Returns the shipping fee charged for the order. */
    public double getShipping() {
        return shipping;
    }

    /** Sets the shipping fee charged for the order. */
    public void setShipping(double shipping) {
        this.shipping = shipping;
    }

    /** Returns the calculated VAT/tax amount. */
    public double getTax() {
        return tax;
    }

    /** Sets the calculated VAT/tax amount. */
    public void setTax(double tax) {
        this.tax = tax;
    }

    /** Returns the final payable order total. */
    public double getTotal() {
        return total;
    }

    /** Sets the final payable order total. */
    public void setTotal(double total) {
        this.total = total;
    }

    /** Returns the payment method code used for the order. */
    public String getPaymentType() {
        return paymentType;
    }

    /** Sets the payment method code. */
    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    /** Returns the shipping method code used for the order. */
    public String getShippingMethod() {
        return shippingMethod;
    }

    /** Sets the shipping method code. */
    public void setShippingMethod(String shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    /** Returns the current order lifecycle status. */
    public String getStatus() {
        return status;
    }

    /** Sets the current order lifecycle status. */
    public void setStatus(String status) {
        this.status = status;
    }

    /** Updates order status using the strongly typed OrderStatus enum. */
    public void setOrderStatus(OrderStatus orderStatus) {
        this.status = orderStatus.name();
    }

    /** Returns whether this order can still be cancelled (not yet shipped or delivered). */
    public boolean canCancel() {
        OrderStatus current = OrderStatus.fromName(status);
        return current != OrderStatus.SHIPPED && current != OrderStatus.DELIVERED;
    }

    /** Returns whether this order is ready to ship (must currently be PAID). */
    public boolean canShip() {
        return OrderStatus.fromName(status) == OrderStatus.PAID;
    }

    /** Returns whether this order has been cancelled. */
    public boolean isCancelled() {
        return OrderStatus.fromName(status) == OrderStatus.CANCELLED;
    }

    /** Returns whether this order is marked as a gift. */
    public boolean isGift() {
        return isGift;
    }

    /** Sets whether this order is marked as a gift. */
    public void setGift(boolean gift) {
        this.isGift = gift;
    }

    /** Returns the optional gift message printed on invoices and confirmation emails. */
    public String getGiftMessage() {
        return giftMessage;
    }

    /** Sets the optional gift message. */
    public void setGiftMessage(String giftMessage) {
        this.giftMessage = giftMessage;
    }

    /** Returns the carrier tracking number once shipped. */
    public String getTrackingNumber() {
        return trackingNumber;
    }

    /** Sets the carrier tracking number when shipping the order. */
    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    /** Returns the shipment timestamp once shipped. */
    public Date getShippedDate() {
        return shippedDate;
    }

    /** Sets the shipment timestamp. */
    public void setShippedDate(Date shippedDate) {
        this.shippedDate = shippedDate;
    }

    /** Returns the coupon code applied to the order, if any. */
    public String getCouponCode() {
        return couponCode;
    }

    /** Sets the coupon code applied to the order. */
    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    /** Returns the loyalty points earned from this order. */
    public int getPointsEarned() {
        return pointsEarned;
    }

    /** Sets the loyalty points earned from this order. */
    public void setPointsEarned(int pointsEarned) {
        this.pointsEarned = pointsEarned;
    }

    /** Returns the loyalty points redeemed on this order. */
    public int getPointsRedeemed() {
        return pointsRedeemed;
    }

    /** Sets the loyalty points redeemed on this order. */
    public void setPointsRedeemed(int pointsRedeemed) {
        this.pointsRedeemed = pointsRedeemed;
    }
}
