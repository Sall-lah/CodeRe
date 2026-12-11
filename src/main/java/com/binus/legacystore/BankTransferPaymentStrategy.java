package com.binus.legacystore;

/**
 * Payment strategy for bank transfer payments.
 */
public class BankTransferPaymentStrategy implements PaymentStrategy {

    @Override
    public boolean pay(Customer customer, double amount, Logger logger) {
        logger.log("Processing BANK_TRANSFER for " + customer.getName());
        return true;
    }
}
