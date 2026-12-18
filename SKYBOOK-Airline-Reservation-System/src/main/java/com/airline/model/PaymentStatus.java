package com.airline.model;

/**
 * Status of a simulated payment transaction.
 */
public enum PaymentStatus {
    SUCCESS,
    FAILED,
    CANCELLED,
    REFUNDED;

    public static PaymentStatus fromString(String text) {
        if (text == null) return SUCCESS;
        for (PaymentStatus ps : values()) {
            if (ps.name().equalsIgnoreCase(text.trim())) {
                return ps;
            }
        }
        return SUCCESS;
    }
}

