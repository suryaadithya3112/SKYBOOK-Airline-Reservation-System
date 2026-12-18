package com.airline.model;

/**
 * Operating status of a flight.
 */
public enum FlightStatus {
    SCHEDULED,
    DELAYED,
    CANCELLED,
    COMPLETED;

    public static FlightStatus fromString(String statusStr) {
        if (statusStr == null) return SCHEDULED;
        try {
            return FlightStatus.valueOf(statusStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return SCHEDULED;
        }
    }
}
