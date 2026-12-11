package com.binus.legacystore;

/**
 * Payment strategy for immediate cash transactions with no transaction ceiling.
 */
public class CashPaymentStrategy implements PaymentStrategy {

    @Override
    public boolean pay(Customer customer, double amount, Logger logger) {
        logger.log("Processing CASH payment of Rp " + amount);
        return true;
    }
}
