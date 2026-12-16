package com.binus.legacystore;

/**
 * Strategy interface for payment execution so new payment channels can be added
 * without modifying PaymentProcessor (Open/Closed Principle).
 */
public interface PaymentStrategy {

    /**
     * Attempts to charge the given amount for a customer and returns true if authorized.
     */
    boolean pay(Customer customer, double amount, Logger logger);
}
