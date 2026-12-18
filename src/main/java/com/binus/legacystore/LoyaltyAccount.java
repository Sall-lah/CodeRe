package com.binus.legacystore;

/**
 * Encapsulates a customer's loyalty points balance and lifetime earning/redemption totals.
 * Note: points would expire after 1 year in production.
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

    /** Credits newly earned points to the balance and lifetime earned counter. */
    public void addEarnedPoints(int points) {
        if (points <= 0) {
            return;
        }
        this.balance += points;
        this.lifetimeEarned += points;
    }

    /** Deducts redeemed points from the balance and records them in lifetime redeemed. */
    public void deductRedeemedPoints(int points) {
        if (points <= 0) {
            return;
        }
        this.balance -= points;
        this.lifetimeRedeemed += points;
    }

    /** Reverses earned points when an order is cancelled so lifetime earned stays reconciled. */
    public void revokeEarnedPoints(int points) {
        if (points <= 0) {
            return;
        }
        this.balance = Math.max(0, this.balance - points);
        this.lifetimeEarned = Math.max(0, this.lifetimeEarned - points);
    }

    /** Restores redeemed points when an order fails or is cancelled. */
    public void restoreRedeemedPoints(int points) {
        if (points <= 0) {
            return;
        }
        this.balance += points;
        this.lifetimeRedeemed = Math.max(0, this.lifetimeRedeemed - points);
    }
}
