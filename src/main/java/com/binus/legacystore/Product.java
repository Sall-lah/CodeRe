package com.binus.legacystore;

/**
 * Represents a catalog product with encapsulated pricing, weight, and stock state.
 */
public class Product {

    private int productId;
    private String name;
    private double price;
    private double weight;
    private int categoryCode;
    private int stockQuantity;
    private boolean isAvailable;

    /** Creates an empty product instance. */
    public Product() {
    }

    /** Creates an available product with default stock (100) and unit weight (1.0 kg). */
    public Product(int id, String name, double price, int categoryCode) {
        this(id, name, price, categoryCode, 1.0, 100);
    }

    /** Creates an available product with explicit shipping weight and initial stock level. */
    public Product(int id, String name, double price, int categoryCode, double weight, int stock) {
        this.productId = id;
        this.name = name;
        this.price = price;
        this.categoryCode = categoryCode;
        this.weight = weight;
        this.stockQuantity = stock;
        this.isAvailable = true;
    }

    /** Returns the unique product identifier. */
    public int getProductId() {
        return productId;
    }

    /** Returns the product display name. */
    public String getName() {
        return name;
    }

    /** Returns the unit price in IDR. */
    public double getPrice() {
        return price;
    }

    /** Returns the unit weight in kilograms used to calculate shipping cost. */
    public double getWeight() {
        return weight;
    }

    /** Returns the numeric category code. */
    public int getCategoryCode() {
        return categoryCode;
    }

    /** Returns the current available stock count. */
    public int getStockQuantity() {
        return stockQuantity;
    }

    /** Updates stock quantity directly when reconciling inventory. */
    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    /** Adjusts stock by a positive (restock) or negative (reserve) delta. */
    public void adjustStock(int delta) {
        this.stockQuantity += delta;
    }

    /** Returns whether the product is currently enabled for purchase. */
    public boolean isAvailable() {
        return isAvailable;
    }

    /** Enables or disables the product for purchase. */
    public void setAvailable(boolean available) {
        this.isAvailable = available;
    }

    /** Returns the human-readable product category label for inventory reports. */
    public String getCategoryLabel() {
        return ProductCategory.fromCode(categoryCode).getLabel();
    }
}
