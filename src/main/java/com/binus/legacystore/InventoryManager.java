package com.binus.legacystore;

import java.util.List;

/**
 * Manages product inventory lookups and stock reservation/restoration.
 */
public class InventoryManager {

    private final List<Product> products;

    /** Creates an inventory manager backed by the given product catalog list. */
    public InventoryManager(List<Product> products) {
        this.products = products;
    }

    /** Finds a product in the catalog by ID, or returns null if missing. */
    public Product findById(int productId) {
        for (Product p : products) {
            if (p.getProductId() == productId) return p;
        }
        return null;
    }

    /** Checks whether the product exists and has at least the requested stock quantity. */
    public boolean isInStock(int productId, int quantity) {
        Product p = findById(productId);
        return p != null && p.getStockQuantity() >= quantity;
    }

    /** Deducts stock when an item is reserved for an order. */
    public void reduceStock(int productId, int quantity) {
        Product p = findById(productId);
        if (p != null) {
            p.adjustStock(-quantity);
        }
    }

    /** Restores stock when an order fails payment or is cancelled. */
    public void restoreStock(int productId, int quantity) {
        Product p = findById(productId);
        if (p != null) {
            p.adjustStock(quantity);
        }
    }

    /** Returns the current stock count for a product, or 0 if not found. */
    public int getStockLevel(int productId) {
        Product p = findById(productId);
        if (p == null) return 0;
        return p.getStockQuantity();
    }

    /** Returns the managed product list. */
    public List<Product> getAllProducts() {
        return products;
    }
}
