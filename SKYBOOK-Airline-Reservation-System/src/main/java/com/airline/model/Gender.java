package com.airline.model;

/**
 * Gender category for passengers.
 */
public enum Gender {
    MALE,
    FEMALE,
    OTHER;

    public static Gender fromString(String genderStr) {
        if (genderStr == null) return OTHER;
        try {
            return Gender.valueOf(genderStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return OTHER;
        }
    }
}
