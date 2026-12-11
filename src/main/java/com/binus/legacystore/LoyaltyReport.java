package com.binus.legacystore;

import java.util.List;

/**
 * Concrete report template displaying each active customer's current loyalty points balance,
 * lifetime points earned, and lifetime points redeemed (FR-8).
 */
public class LoyaltyReport extends AbstractReport {

    private final List<Customer> customers;

    /** Creates a loyalty report over the given customer directory. */
    public LoyaltyReport(List<Customer> customers) {
        this.customers = customers;
    }

    @Override
    protected String getTitle() {
        return "            LOYALTY REPORT                          ";
    }

    @Override
    protected String buildSummary() {
        int activeCount = 0;
        int totalBalance = 0;
        int totalEarned = 0;
        int totalRedeemed = 0;

        for (Customer c : customers) {
            if (!c.isActive()) {
                continue;
            }
            activeCount++;
            LoyaltyAccount account = c.getLoyaltyAccount();
            totalBalance += account.getBalance();
            totalEarned += account.getLifetimeEarned();
            totalRedeemed += account.getLifetimeRedeemed();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Active Customers: ").append(activeCount).append("\n");
        sb.append("Total Active Balance: ").append(totalBalance).append(" pts\n");
        sb.append("Total Lifetime Earned: ").append(totalEarned).append(" pts\n");
        sb.append("Total Lifetime Redeemed: ").append(totalRedeemed).append(" pts\n");
        return sb.toString();
    }

    @Override
    protected String getDetailsHeading() {
        return "Active Customer Loyalty Balances:";
    }

    @Override
    protected String buildDetails() {
        StringBuilder sb = new StringBuilder();
        for (Customer c : customers) {
            if (!c.isActive()) {
                continue;
            }
            LoyaltyAccount account = c.getLoyaltyAccount();
            sb.append(c.getId()).append(" - ").append(c.getName())
              .append(" (").append(c.getCustomerTypeLabel()).append(")")
              .append(" | Balance: ").append(account.getBalance())
              .append(" | Earned: ").append(account.getLifetimeEarned())
              .append(" | Redeemed: ").append(account.getLifetimeRedeemed())
              .append("\n");
        }
        return sb.toString();
    }
}
