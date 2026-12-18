package com.airline.model;

/**
 * User roles in the Airline Reservation System.
 */
public enum Role {
    ADMIN,
    CUSTOMER;

    public static Role fromString(String roleStr) {
        if (roleStr == null) return CUSTOMER;
        try {
            return Role.valueOf(roleStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return CUSTOMER;
        }
    }
}
