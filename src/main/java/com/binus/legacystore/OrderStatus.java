package com.binus.legacystore;

/**
 * Represents valid order lifecycle states so status checks do not rely on raw string literals.
 */
public enum OrderStatus {
    PENDING,
    PAID,
    SHIPPED,
    DELIVERED,
    CANCELLED;

    /** Parses a legacy status string into its enum constant. */
    public static OrderStatus fromName(String status) {
        if (status == null) {
            return PENDING;
        }
        return OrderStatus.valueOf(status.toUpperCase());
    }
}
