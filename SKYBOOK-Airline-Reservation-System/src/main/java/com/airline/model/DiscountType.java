package com.airline.model;

/**
 * Type of discount offered by promotional coupons.
 */
public enum DiscountType {
    PERCENTAGE,
    FLAT;

    public static DiscountType fromString(String text) {
        if (text == null) return PERCENTAGE;
        for (DiscountType dt : values()) {
            if (dt.name().equalsIgnoreCase(text.trim())) {
                return dt;
            }
        }
        return PERCENTAGE;
    }
}

