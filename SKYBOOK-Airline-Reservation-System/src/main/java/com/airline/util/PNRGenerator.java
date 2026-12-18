package com.airline.util;

import java.security.SecureRandom;

/**
 * Utility for generating unique, readable 6-character Passenger Name Records (PNR).
 */
public class PNRGenerator {
    // Unambiguous character set (no 0/O or 1/I)
    private static final String CHAR_POOL = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int PNR_LENGTH = 6;
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Generates a 6-character random alphanumeric PNR.
     * Example: "SW8492", "K7MN89"
     */
    public static String generatePNR() {
        StringBuilder sb = new StringBuilder(PNR_LENGTH);
        for (int i = 0; i < PNR_LENGTH; i++) {
            int index = RANDOM.nextInt(CHAR_POOL.length());
            sb.append(CHAR_POOL.charAt(index));
        }
        return sb.toString();
    }
}
