package com.binus.legacystore;

/**
 * Polymorphic Strategy enum encapsulating tier-specific discount, invoice banner,
 * and email greeting rules so customer-type conditionals are never scattered across classes.
 */
public enum CustomerType {

    REGULAR(1, "REGULAR", 1.0) {
        @Override
        public double calculateDiscount(double subtotal) {
            return 0;
        }
    },

    MEMBER(2, "MEMBER", 1.5) {
        private static final double MEMBER_DISCOUNT_RATE = 0.05;

        @Override
        public double calculateDiscount(double subtotal) {
            return subtotal * MEMBER_DISCOUNT_RATE;
        }

        @Override
        public String getInvoiceBanner(String taxId) {
            return ">>> MEMBER <<<\n";
        }

        @Override
        public String getEmailGreeting() {
            return "Member Customer - Enjoy your 5% discount!\n";
        }
    },

    VIP(3, "VIP", 2.0) {
        private static final double STANDARD_RATE = 0.10;
        private static final double HIGH_TIER_RATE = 0.15;

        @Override
        public double calculateDiscount(double subtotal) {
            if (subtotal > SystemConstants.VIP_THRESHOLD_HIGH) {
                return subtotal * HIGH_TIER_RATE;
            }
            return subtotal * STANDARD_RATE;
        }

        @Override
        public String getInvoiceBanner(String taxId) {
            return ">>> VIP CUSTOMER <<<\n";
        }

        @Override
        public String getEmailGreeting() {
            return "VIP Customer - Thank you for your loyalty!\n";
        }
    },

    CORPORATE(4, "CORPORATE", 1.2) {
        private static final double STANDARD_RATE = 0.08;
        private static final double HIGH_TIER_RATE = 0.12;

        @Override
        public double calculateDiscount(double subtotal) {
            if (subtotal > SystemConstants.CORPORATE_THRESHOLD_HIGH) {
                return subtotal * HIGH_TIER_RATE;
            }
            return subtotal * STANDARD_RATE;
        }

        @Override
        public String getInvoiceBanner(String taxId) {
            StringBuilder sb = new StringBuilder(">>> CORPORATE CUSTOMER <<<\n");
            if (taxId != null) {
                sb.append("Tax ID: ").append(taxId).append("\n");
            }
            return sb.toString();
        }
    };

    private final int code;
    private final String label;
    private final double loyaltyPointsRate;

    CustomerType(int code, String label, double loyaltyPointsRate) {
        this.code = code;
        this.label = label;
        this.loyaltyPointsRate = loyaltyPointsRate;
    }

    /** Returns loyalty points earned per Rp 10,000 spent for this customer tier. */
    public double getLoyaltyPointsRate() {
        return loyaltyPointsRate;
    }

    /** Calculates the tier-specific merchandise discount for the given subtotal. */
    public abstract double calculateDiscount(double subtotal);

    /** Returns the optional invoice highlight banner for this tier. */
    public String getInvoiceBanner(String taxId) {
        return "";
    }

    /** Returns the optional tier greeting line included in confirmation emails. */
    public String getEmailGreeting() {
        return "";
    }

    /** Returns the legacy numeric tier code. */
    public int getCode() {
        return code;
    }

    /** Returns the human-readable tier label. */
    public String getLabel() {
        return label;
    }

    /** Resolves a legacy integer tier code into its CustomerType strategy, or null if unknown. */
    public static CustomerType fromCode(int code) {
        for (CustomerType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }
}
