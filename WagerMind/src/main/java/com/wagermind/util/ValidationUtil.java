package com.wagermind.util;

import java.util.regex.Pattern;

public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
            );

    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[A-Za-z0-9_]{3,30}$");

    private ValidationUtil() {
        // Prevent object creation.
    }

    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return isNotEmpty(email)
                && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidUsername(String username) {
        return isNotEmpty(username)
                && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null
                && password.length() >= 8
                && password.length() <= 128;
    }

    public static boolean isValidName(String name) {
        return isNotEmpty(name)
                && name.trim().length() >= 2
                && name.trim().length() <= 100;
    }

    public static boolean isValidPositiveNumber(String value) {
        if (!isNotEmpty(value)) {
            return false;
        }

        try {
            return Double.parseDouble(value) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidInteger(String value) {
        if (!isNotEmpty(value)) {
            return false;
        }

        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidQuestionCount(int count) {
        return count >= 1 && count <= 100;
    }

    public static boolean isValidDifficulty(String difficulty) {
        if (!isNotEmpty(difficulty)) {
            return false;
        }

        return difficulty.equalsIgnoreCase("EASY")
                || difficulty.equalsIgnoreCase("MEDIUM")
                || difficulty.equalsIgnoreCase("HARD");
    }

    public static boolean isValidRole(String role) {
        if (!isNotEmpty(role)) {
            return false;
        }

        return role.equalsIgnoreCase("USER")
                || role.equalsIgnoreCase("ADMIN");
    }

    public static String sanitizeText(String value) {
        if (value == null) {
            return "";
        }

        return value.trim();
    }
}