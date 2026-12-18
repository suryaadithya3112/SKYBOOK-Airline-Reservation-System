package com.airline.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.HexFormat;

/**
 * Enterprise security utility for password hashing and verification.
 * Implements PBKDF2WithHmacSHA256 with 65,536 iterations, 256-bit derived key
 * length,
 * cryptographically secure random salting, constant-time verification, and
 * backward
 * compatibility with legacy SHA-256 hashes.
 */
public class PasswordUtils {

    private static final SecureRandom RANDOM = new SecureRandom();
    public static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    public static final int ITERATIONS = 65536;
    public static final int KEY_LENGTH_BITS = 256;
    public static final String PBKDF2_PREFIX = "PBKDF2$";

    /**
     * Generates a cryptographically strong 16-byte random salt as a hex string (32
     * characters).
     */
    public static String generateSalt() {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return HexFormat.of().formatHex(salt);
    }

    /**
     * Hashes a plaintext password with a salt using PBKDF2WithHmacSHA256 (65,536
     * iterations).
     * Output format: "PBKDF2$65536$<saltHex>$<derivedKeyHex>"
     *
     * @param password Plaintext password
     * @param saltHex  Hex string salt (at least 16 bytes / 32 hex chars)
     * @return Formatted PBKDF2 hash string
     */
    public static String hashPassword(String password, String saltHex) {
        if (password == null || saltHex == null) {
            throw new IllegalArgumentException("Password and salt must not be null");
        }
        try {
            byte[] saltBytes = HexFormat.of().parseHex(saltHex);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH_BITS);
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] hash = skf.generateSecret(spec).getEncoded();
            String hashHex = HexFormat.of().formatHex(hash);
            return PBKDF2_PREFIX + ITERATIONS + "$" + saltHex + "$" + hashHex;
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("PBKDF2 algorithm error: " + e.getMessage(), e);
        }
    }

    /**
     * Legacy single-round SHA-256 hash calculation for backward compatibility with
     * existing accounts.
     *
     * @param password Plaintext password
     * @param salt     Hex string salt
     * @return 64-character lowercase hex digest of SHA-256(password + salt)
     */
    public static String hashPasswordLegacySha256(String password, String salt) {
        if (password == null || salt == null) {
            throw new IllegalArgumentException("Password and salt must not be null");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String saltedInput = password + salt;
            byte[] hashBytes = digest.digest(saltedInput.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available in current JRE", e);
        }
    }

    /**
     * Verifies that a plaintext password matches the stored hash using
     * constant-time comparison.
     * Automatically handles modern PBKDF2 hashes as well as legacy SHA-256 hashes.
     *
     * @param password     Plaintext password attempted by user
     * @param salt         Salt stored in database
     * @param expectedHash Hash stored in database (PBKDF2 or legacy SHA-256)
     * @return true if password matches, false otherwise
     */
    public static boolean verifyPassword(String password, String salt, String expectedHash) {
        if (password == null || salt == null || expectedHash == null) {
            return false;
        }

        if (expectedHash.startsWith(PBKDF2_PREFIX)) {
            // Expected format: PBKDF2$<iterations>$<saltHex>$<hashHex>
            String[] parts = expectedHash.split("\\$");
            if (parts.length != 4) {
                return false;
            }
            int iterations;
            try {
                iterations = Integer.parseInt(parts[1]);
            } catch (NumberFormatException e) {
                return false;
            }
            String saltPart = parts[2];
            String expectedHashHex = parts[3];

            try {
                byte[] saltBytes = HexFormat.of().parseHex(saltPart);
                PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), saltBytes, iterations, KEY_LENGTH_BITS);
                SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITHM);
                byte[] testHash = skf.generateSecret(spec).getEncoded();
                String testHashHex = HexFormat.of().formatHex(testHash);

                return MessageDigest.isEqual(
                        testHashHex.getBytes(StandardCharsets.UTF_8),
                        expectedHashHex.getBytes(StandardCharsets.UTF_8));
            } catch (Exception e) {
                return false;
            }
        } else {
            // Legacy SHA-256 fallback
            String actualLegacyHash = hashPasswordLegacySha256(password, salt);
            return MessageDigest.isEqual(
                    actualLegacyHash.getBytes(StandardCharsets.UTF_8),
                    expectedHash.getBytes(StandardCharsets.UTF_8));
        }
    }

    /*
     * Checks if a stored password hash is in legacy format and eligible for
     * upgrade.
     */
    public static boolean isLegacyHash(String storedHash) {
        return storedHash != null && !storedHash.startsWith(PBKDF2_PREFIX);
    }
}
