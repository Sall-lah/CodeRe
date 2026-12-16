package com.binus.legacystore;

import java.util.HashMap;
import java.util.Map;

/**
 * Context and Simple Factory resolving {@link PaymentStrategy} implementations by payment type,
 * replacing the legacy if/else chain and inconsistent method signatures.
 */
public class PaymentProcessor {

    private final Logger logger = new Logger("[PAY]");
    private final Map<String, PaymentStrategy> strategies = new HashMap<>();

    /** Registers the four default store payment strategies. */
    public PaymentProcessor() {
        registerStrategy("CASH", new CashPaymentStrategy());
        registerStrategy("CREDIT_CARD", new CreditCardPaymentStrategy());
        registerStrategy("BANK_TRANSFER", new BankTransferPaymentStrategy());
        registerStrategy("E_WALLET", new EWalletPaymentStrategy());
    }

    /** Registers or replaces a payment strategy so new payment channels stay Open/Closed. */
    public void registerStrategy(String paymentType, PaymentStrategy strategy) {
        strategies.put(paymentType, strategy);
    }

    /** Resolves and executes the payment strategy registered for the given payment type. */
    public boolean processPayment(String paymentType, Customer customer, double amount) {
        PaymentStrategy strategy = strategies.get(paymentType);
        if (strategy == null) {
            logger.log("Unknown payment type: " + paymentType);
            return false;
        }
        return strategy.pay(customer, amount, logger);
    }
}
