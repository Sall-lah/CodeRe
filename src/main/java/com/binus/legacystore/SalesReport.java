package com.binus.legacystore;

import java.util.List;

/**
 * Concrete report template summarizing revenue, discounts, taxes, shipping, and order statuses.
 */
public class SalesReport extends AbstractReport {

    private final List<Order> orders;

    /** Creates a sales report over the given order list. */
    public SalesReport(List<Order> orders) {
        this.orders = orders;
    }

    @Override
    protected String getTitle() {
        return "              SALES REPORT                          ";
    }

    @Override
    protected String buildSummary() {
        double totalSales = 0;
        double totalDiscount = 0;
        double totalTax = 0;
        double totalShipping = 0;
        int orderCount = 0;

        for (Order o : orders) {
            if (!o.isCancelled()) {
                totalSales += o.getTotal();
                totalDiscount += o.getDiscount();
                totalTax += o.getTax();
                totalShipping += o.getShipping();
                orderCount++;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Total Orders: ").append(orderCount).append("\n");
        sb.append("Total Sales: Rp ").append(totalSales).append("\n");
        sb.append("Total Discount: Rp ").append(totalDiscount).append("\n");
        sb.append("Total Tax: Rp ").append(totalTax).append("\n");
        sb.append("Total Shipping: Rp ").append(totalShipping).append("\n");
        sb.append("Average Order Value: Rp ");
        sb.append(orderCount > 0 ? (totalSales / orderCount) : "0").append("\n");
        return sb.toString();
    }

    @Override
    protected String getDetailsHeading() {
        return "Order Details:";
    }

    @Override
    protected String buildDetails() {
        StringBuilder sb = new StringBuilder();
        for (Order o : orders) {
            sb.append("Order #").append(o.getOrderId())
              .append(" - ").append(o.getStatus())
              .append(" - Rp ").append(o.getTotal()).append("\n");
        }
        return sb.toString();
    }
}
