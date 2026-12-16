package com.binus.legacystore;

/**
 * Payment strategy for credit card transactions enforcing the Rp 100,000,000 per-order cap.
 */
public class CreditCardPaymentStrategy implements PaymentStrategy {

    private static final double MAX_LIMIT = 100_000_000;

    @Override
    public boolean pay(Customer customer, double amount, Logger logger) {
        logger.log("Processing CREDIT_CARD payment for " + customer.getName() + " of Rp " + amount);
        if (amount > MAX_LIMIT) {
            logger.log("Amount exceeds credit card limit");
            return false;
        }
        return true;
    }
}
