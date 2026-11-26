package com.wagermind.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtil {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

    private static final int ITERATIONS = 600_000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private static final String FORMAT = "pbkdf2_sha256";

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private PasswordUtil() {
        // Prevent object creation.
    }

    /**
     * Generates a secure password hash.
     *
     * Stored format:
     * pbkdf2_sha256$iterations$salt$hash
     *
     * @param password plain-text password
     * @return encoded password hash
     * @throws GeneralSecurityException if hashing fails
     */
    public static String hashPassword(String password)
            throws GeneralSecurityException {

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Password cannot be null or empty."
            );
        }

        byte[] salt = new byte[SALT_LENGTH];
        SECURE_RANDOM.nextBytes(salt);

        byte[] hash = generateHash(
                password.toCharArray(),
                salt,
                ITERATIONS
        );

        return FORMAT + "$"
                + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Verifies a plain-text password against a stored hash.
     *
     * @param password plain-text password
     * @param storedHash previously generated password hash
     * @return true if the password matches
     */
    public static boolean verifyPassword(
            String password,
            String storedHash) {

        if (password == null || storedHash == null) {
            return false;
        }

        try {
            String[] parts = storedHash.split("\\$");

            if (parts.length != 4 || !FORMAT.equals(parts[0])) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            // Reject invalid or excessively large iteration values.
            if (iterations < 10_000 || iterations > 2_000_000) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            if (salt.length < 16 || expectedHash.length != KEY_LENGTH / 8) {
                return false;
            }

            byte[] actualHash = generateHash(
                    password.toCharArray(),
                    salt,
                    iterations
            );

            return MessageDigest.isEqual(expectedHash, actualHash);

        } catch (GeneralSecurityException
                | IllegalArgumentException e) {

            return false;
        }
    }

    /**
     * Generates a PBKDF2 hash using the supplied salt.
     */
    private static byte[] generateHash(
            char[] password,
            byte[] salt,
            int iterations) throws GeneralSecurityException {

        PBEKeySpec keySpec = new PBEKeySpec(
                password,
                salt,
                iterations,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(ALGORITHM);

            return factory.generateSecret(keySpec).getEncoded();

        } finally {
            keySpec.clearPassword();

            // Clear the temporary password character array.
            java.util.Arrays.fill(password, '\0');
        }
    }
}