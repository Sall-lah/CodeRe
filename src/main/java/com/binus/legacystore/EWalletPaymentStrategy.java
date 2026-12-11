package com.binus.legacystore;

/**
 * Payment strategy for e-wallet transactions enforcing the Rp 20,000,000 per-order cap.
 */
public class EWalletPaymentStrategy implements PaymentStrategy {

    private static final double MAX_LIMIT = 20_000_000;

    @Override
    public boolean pay(Customer customer, double amount, Logger logger) {
        logger.log("Handling E_WALLET payment of Rp " + amount + " for " + customer.getName());
        if (amount > MAX_LIMIT) {
            logger.log("Amount exceeds e-wallet limit");
            return false;
        }
        return true;
    }
}
