package com.binus.legacystore;

/**
 * Represents a single line item inside an Order with encapsulated pricing fields.
 */
public class OrderItem {

    private int productId;
    private String productName;
    private int quantity;
    private double unitPrice;
    private double subtotal;

    /** Creates an empty order item. */
    public OrderItem() {
    }

    /**
     * Creates a line item and computes its subtotal upfront so pricing stays consistent with unit price.
     */
    public OrderItem(int productId, String productName, int quantity, double unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = quantity * unitPrice;
    }

    /** Returns the referenced product ID. */
    public int getProductId() {
        return productId;
    }

    /** Returns the product name snapshot captured at order time. */
    public String getProductName() {
        return productName;
    }

    /** Returns the product name truncated to fit fixed-width invoice columns. */
    public String getDisplayName(int maxLength) {
        if (productName != null && productName.length() > maxLength) {
            return productName.substring(0, maxLength);
        }
        return productName;
    }

    /** Returns the ordered quantity. */
    public int getQuantity() {
        return quantity;
    }

    /** Returns the unit price snapshot captured at order time. */
    public double getUnitPrice() {
        return unitPrice;
    }

    /** Returns the line-item subtotal (quantity * unitPrice). */
    public double getSubtotal() {
        return subtotal;
    }
}
