package com.binus.legacystore;

/**
 * Maps legacy numeric product category codes to strongly typed category labels.
 */
public enum ProductCategory {
    ELECTRONICS(1, "Electronics"),
    BOOKS(2, "Books"),
    CLOTHING(3, "Clothing"),
    FOOD(4, "Food"),
    OTHER(5, "Other");

    private final int code;
    private final String label;

    ProductCategory(int code, String label) {
        this.code = code;
        this.label = label;
    }

    /** Returns the legacy numeric code associated with this category. */
    public int getCode() {
        return code;
    }

    /** Returns the human-readable label displayed in inventory reports. */
    public String getLabel() {
        return label;
    }

    /** Resolves a legacy integer category code, defaulting to OTHER for unknown codes. */
    public static ProductCategory fromCode(int code) {
        for (ProductCategory category : values()) {
            if (category.code == code) {
                return category;
            }
        }
        return OTHER;
    }
}
