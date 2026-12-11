package com.binus.legacystore;

/**
 * Shared store-wide business constants retained after removing speculative dead flags.
 */
public final class SystemConstants {

    /** Standard Indonesian VAT rate applied to taxable order subtotals. */
    public static final double TAX_RATE = 0.11;

    /** Subtotal threshold above which VIP customers receive the higher 15% discount tier. */
    public static final double VIP_THRESHOLD_HIGH = 1_000_000;

    /** Subtotal threshold above which corporate customers receive the higher 12% discount tier. */
    public static final double CORPORATE_THRESHOLD_HIGH = 5_000_000;

    /** Stock threshold below which products are flagged as low stock in inventory reports. */
    public static final int LOW_STOCK_THRESHOLD = 10;

    private SystemConstants() {
    }
}
