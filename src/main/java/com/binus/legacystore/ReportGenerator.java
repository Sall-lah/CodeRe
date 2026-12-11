package com.binus.legacystore;

import java.util.List;

/**
 * Facade delegating report generation to {@link AbstractReport} template subclasses while
 * preserving existing public entry points.
 */
public class ReportGenerator {

    /** Generates a sales summary report excluding cancelled orders. */
    public String generateSalesReport(List<Order> orders, List<Customer> customers) {
        return new SalesReport(orders).generate();
    }

    /** Generates a customer breakdown report by tier and cumulative spending. */
    public String generateCustomerReport(List<Customer> customers, List<Order> orders) {
        return new CustomerReport(customers).generate();
    }

    /** Generates an inventory valuation and stock alert report. */
    public String generateInventoryReport(List<Product> products) {
        return new InventoryReport(products).generate();
    }

    /** Generates a loyalty report for active customers (FR-8). */
    public String generateLoyaltyReport(List<Customer> customers) {
        return new LoyaltyReport(customers).generate();
    }
}
