package com.binus.legacystore;

import java.util.List;

/**
 * Concrete report template summarizing inventory stock levels and total catalog valuation.
 */
public class InventoryReport extends AbstractReport {

    private final List<Product> products;

    /** Creates an inventory report over the given product catalog. */
    public InventoryReport(List<Product> products) {
        this.products = products;
    }

    @Override
    protected String getTitle() {
        return "            INVENTORY REPORT                        ";
    }

    @Override
    protected String buildSummary() {
        int outOfStockCount = 0;
        int lowStockCount = 0;
        double totalInventoryValue = 0;

        for (Product p : products) {
            if (p.getStockQuantity() == 0) {
                outOfStockCount++;
            } else if (p.getStockQuantity() < SystemConstants.LOW_STOCK_THRESHOLD) {
                lowStockCount++;
            }
            totalInventoryValue += p.getPrice() * p.getStockQuantity();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Total Products: ").append(products.size()).append("\n");
        sb.append("Out of Stock: ").append(outOfStockCount).append("\n");
        sb.append("Low Stock (<10): ").append(lowStockCount).append("\n");
        sb.append("Total Inventory Value: Rp ").append(totalInventoryValue).append("\n");
        return sb.toString();
    }

    @Override
    protected String getDetailsHeading() {
        return "Product List:";
    }

    @Override
    protected String buildDetails() {
        StringBuilder sb = new StringBuilder();
        for (Product p : products) {
            sb.append(p.getProductId()).append(" - ").append(p.getName())
              .append(" (").append(p.getCategoryLabel()).append(")")
              .append(" - Stock: ").append(p.getStockQuantity())
              .append(" - Price: Rp ").append(p.getPrice()).append("\n");
        }
        return sb.toString();
    }
}
