package com.clinic.security;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public final class InputValidator {
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+]?[0-9\\s\\-()]{7,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_.-]{3,40}$");

    private InputValidator() {}

    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > 255) {
            throw new IllegalArgumentException(fieldName + " exceeds maximum length (255).");
        }
        return trimmed;
    }

    public static int parseAge(String ageText) {
        String s = requireNonBlank(ageText, "Age");
        try {
            int age = Integer.parseInt(s);
            if (age < 0 || age > 130) {
                throw new IllegalArgumentException("Age must be between 0 and 130.");
            }
            return age;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Age must be a valid whole number.");
        }
    }

    public static String validatePhone(String phone, String fieldName) {
        String s = requireNonBlank(phone, fieldName);
        if (!PHONE_PATTERN.matcher(s).matches()) {
            throw new IllegalArgumentException(fieldName + " format is invalid (7-20 digits, +, -, spaces allowed).");
        }
        return s;
    }

    public static String validateOptionalEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "";
        }
        String s = email.trim();
        if (!EMAIL_PATTERN.matcher(s).matches()) {
            throw new IllegalArgumentException("Email address format is invalid.");
        }
        return s;
    }

    public static BigDecimal parsePositiveAmount(String amountText, String fieldName) {
        String s = requireNonBlank(amountText, fieldName);
        try {
            BigDecimal amount = new BigDecimal(s);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(fieldName + " must be greater than 0.");
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid decimal number.");
        }
    }

    public static BigDecimal parseNonNegativeAmount(String amountText, String fieldName) {
        String s = requireNonBlank(amountText, fieldName);
        try {
            BigDecimal amount = new BigDecimal(s);
            if (amount.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(fieldName + " cannot be negative.");
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid decimal number.");
        }
    }

    public static LocalDate parseDate(String dateText, String fieldName) {
        String s = requireNonBlank(dateText, fieldName);
        try {
            return LocalDate.parse(s);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " must be in YYYY-MM-DD format (e.g. 2026-12-15).");
        }
    }

    public static LocalTime parseTime(String timeText, String fieldName) {
        String s = requireNonBlank(timeText, fieldName);
        try {
            return LocalTime.parse(s);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " must be in HH:MM format (e.g. 14:30).");
        }
    }

    public static String validateUsername(String username) {
        String s = requireNonBlank(username, "Username");
        if (!USERNAME_PATTERN.matcher(s).matches()) {
            throw new IllegalArgumentException("Username must be 3-40 characters (letters, digits, _, ., -).");
        }
        return s;
    }
}
