package com.binus.legacystore;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Concrete report template summarizing customer tier distribution and lifetime spend.
 */
public class CustomerReport extends AbstractReport {

    private final List<Customer> customers;

    /** Creates a customer report over the given customer directory. */
    public CustomerReport(List<Customer> customers) {
        this.customers = customers;
    }

    @Override
    protected String getTitle() {
        return "            CUSTOMER REPORT                         ";
    }

    @Override
    protected String buildSummary() {
        int activeCustomers = 0;
        Map<CustomerType, Integer> tierCounts = new EnumMap<>(CustomerType.class);
        for (CustomerType type : CustomerType.values()) {
            tierCounts.put(type, 0);
        }

        for (Customer c : customers) {
            if (c.isActive()) {
                activeCustomers++;
            }
            CustomerType type = c.getCustomerTypeEnum();
            if (type != null) {
                tierCounts.put(type, tierCounts.get(type) + 1);
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Total Customers: ").append(customers.size()).append("\n");
        sb.append("Active Customers: ").append(activeCustomers).append("\n");
        sb.append("  Regular: ").append(tierCounts.get(CustomerType.REGULAR)).append("\n");
        sb.append("  Member: ").append(tierCounts.get(CustomerType.MEMBER)).append("\n");
        sb.append("  VIP: ").append(tierCounts.get(CustomerType.VIP)).append("\n");
        sb.append("  Corporate: ").append(tierCounts.get(CustomerType.CORPORATE)).append("\n");
        return sb.toString();
    }

    @Override
    protected String getDetailsHeading() {
        return "Customer List:";
    }

    @Override
    protected String buildDetails() {
        StringBuilder sb = new StringBuilder();
        for (Customer c : customers) {
            sb.append(c.getId()).append(" - ").append(c.getName())
              .append(" (").append(c.getCustomerTypeLabel()).append(")")
              .append(" - Spent: Rp ").append(c.getTotalSpent()).append("\n");
        }
        return sb.toString();
    }
}
