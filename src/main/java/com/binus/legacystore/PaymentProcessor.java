package com.binus.legacystore;

/**
 * Processes customer payments according to the chosen payment type and transaction limits.
 */
public class PaymentProcessor {

    private final Logger logger = new Logger("[PAY]");

    /** Routes payment execution to the handler matching the given payment type. */
    public boolean processPayment(String paymentType, Customer customer, double amount) {
        boolean success;
        if (paymentType.equals("CASH")) {
            success = processCash(amount);
        } else if (paymentType.equals("CREDIT_CARD")) {
            success = processCreditCard(customer, amount);
        } else if (paymentType.equals("BANK_TRANSFER")) {
            success = processBankTransfer(customer);
        } else if (paymentType.equals("E_WALLET")) {
            success = handleEWallet(amount, customer);
        } else {
            logger.log("Unknown payment type: " + paymentType);
            success = false;
        }
        return success;
    }

    /** Processes an immediate cash payment. */
    public boolean processCash(double amount) {
        logger.log("Processing CASH payment of Rp " + amount);
        return true;
    }

    /** Processes a credit card payment while enforcing the Rp 100,000,000 limit. */
    public boolean processCreditCard(Customer customer, double amount) {
        logger.log("Processing CREDIT_CARD payment for " + customer.getName() + " of Rp " + amount);
        if (amount > 100000000) {
            logger.log("Amount exceeds credit card limit");
            return false;
        }
        return true;
    }

    /** Processes a bank transfer payment. */
    public boolean processBankTransfer(Customer customer) {
        logger.log("Processing BANK_TRANSFER for " + customer.getName());
        return true;
    }

    /** Processes an e-wallet payment while enforcing the Rp 20,000,000 limit. */
    public boolean handleEWallet(double amount, Customer customer) {
        logger.log("Handling E_WALLET payment of Rp " + amount + " for " + customer.getName());
        if (amount > 20000000) {
            logger.log("Amount exceeds e-wallet limit");
            return false;
        }
        return true;
    }
}
