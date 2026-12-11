package com.binus.legacystore;

/**
 * Encapsulates a customer's loyalty points balance and lifetime earning/redemption totals.
 */
public class LoyaltyAccount {

    private int balance;
    private int lifetimeEarned;
    private int lifetimeRedeemed;

    /** Returns the customer's current redeemable points balance. */
    public int getBalance() {
        return balance;
    }

    /** Returns total lifetime points earned across non-cancelled orders. */
    public int getLifetimeEarned() {
        return lifetimeEarned;
    }

    /** Returns total lifetime points redeemed across non-cancelled orders. */
    public int getLifetimeRedeemed() {
        return lifetimeRedeemed;
    }

    /** Credits newly earned points to the account. */
    public void addEarnedPoints(int points) {
        // Stub for TDD Red phase
    }

    /** Deducts redeemed points from the account. */
    public void deductRedeemedPoints(int points) {
        // Stub for TDD Red phase
    }

    /** Reverses earned points when an order is cancelled. */
    public void revokeEarnedPoints(int points) {
        // Stub for TDD Red phase
    }

    /** Restores redeemed points when an order fails or is cancelled. */
    public void restoreRedeemedPoints(int points) {
        // Stub for TDD Red phase
    }
}
