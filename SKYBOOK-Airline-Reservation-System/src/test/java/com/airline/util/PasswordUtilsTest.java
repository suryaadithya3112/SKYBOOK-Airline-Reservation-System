package com.airline.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordUtilsTest {

    @Test
    @DisplayName("Salt generation creates unique 16-byte random hex values")
    void testSaltGeneration() {
        String salt1 = PasswordUtils.generateSalt();
        String salt2 = PasswordUtils.generateSalt();

        assertNotNull(salt1);
        assertNotNull(salt2);
        assertEquals(32, salt1.length(), "Salt should be 32 hex characters (16 bytes)");
        assertNotEquals(salt1, salt2, "Two generated salts should not be equal");
    }

    @Test
    @DisplayName("PBKDF2WithHmacSHA256 password hashing and constant-time verification")
    void testPasswordHashingAndVerification() {
        String password = "SecretPassword123!";
        String salt = PasswordUtils.generateSalt();

        String hash = PasswordUtils.hashPassword(password, salt);
        assertNotNull(hash);
        assertTrue(hash.startsWith("PBKDF2$65536$"), "Hash should start with PBKDF2 algorithm identifier");

        assertTrue(PasswordUtils.verifyPassword(password, salt, hash), "Password verification must succeed for valid password");
        assertFalse(PasswordUtils.verifyPassword("WrongPassword", salt, hash), "Password verification must fail for invalid password");
        assertFalse(PasswordUtils.isLegacyHash(hash), "Modern hash should not be detected as legacy");
    }

    @Test
    @DisplayName("Legacy SHA-256 backward compatibility verification for existing accounts")
    void testLegacySha256Compatibility() {
        // Known test vector from Version 1/seed data:
        // admin123 + d9f8e7c6b5a41320 = 581defa838f19c29f00020c1805c6f4d2d1b6531a0188e05daee78327bdaf3ea
        String password = "admin123";
        String salt = "d9f8e7c6b5a41320";
        String legacySha256Hash = "581defa838f19c29f00020c1805c6f4d2d1b6531a0188e05daee78327bdaf3ea";

        assertTrue(PasswordUtils.isLegacyHash(legacySha256Hash), "SHA-256 hash must be detected as legacy");
        assertTrue(PasswordUtils.verifyPassword(password, salt, legacySha256Hash), "Legacy SHA-256 password verification must succeed");
        assertFalse(PasswordUtils.verifyPassword("wrongAdminPass", salt, legacySha256Hash), "Legacy verification must reject incorrect password");
    }

    @Test
    @DisplayName("PNR generation generates distinct 6-character uppercase alphanumeric tokens")
    void testPNRGeneration() {
        String pnr1 = PNRGenerator.generatePNR();
        String pnr2 = PNRGenerator.generatePNR();

        assertNotNull(pnr1);
        assertNotNull(pnr2);
        assertEquals(6, pnr1.length(), "PNR must be 6 characters");
        assertEquals(6, pnr2.length(), "PNR must be 6 characters");
        assertNotEquals(pnr1, pnr2, "Generated PNRs should be distinct");
        assertTrue(pnr1.matches("[A-Z0-9]{6}"), "PNR must only contain uppercase alphanumeric characters");
    }
}
