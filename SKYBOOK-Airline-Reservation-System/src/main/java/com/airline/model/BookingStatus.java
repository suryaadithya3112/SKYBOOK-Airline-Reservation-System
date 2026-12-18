package com.airline.model;

/**
 * Status of an airline booking / reservation.
 */
public enum BookingStatus {
    CONFIRMED,
    CANCELLED,
    COMPLETED;

    public static BookingStatus fromString(String statusStr) {
        if (statusStr == null) return CONFIRMED;
        try {
            return BookingStatus.valueOf(statusStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return CONFIRMED;
        }
    }
}
