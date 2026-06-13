package com.bank.util;

import com.bank.exception.InvalidAmountException;
import java.util.regex.Pattern;

/**
 * Utility class providing validation methods for inputs.
 * Demonstrates input validation practices which are crucial for security (SQL Injection prevention, data integrity).
 */
public class ValidationUtil {

    // Standard email regex pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );

    // Matches standard phone numbers (10 to 15 digits with optional '+' prefix)
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^\\+?[0-9]{10,15}$"
    );

    // Prevents instantiating this utility class
    private ValidationUtil() {}

    /**
     * Validates if a name is not empty and consists of letters and spaces.
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        String trimmed = name.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 100 && trimmed.matches("^[a-zA-Z\\s]+$");
    }

    /**
     * Validates if email format is correct.
     */
    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Validates if phone number format is correct.
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * Checks if a monetary amount is positive and valid.
     *
     * @param amount the amount to validate
     * @throws InvalidAmountException if amount is negative or zero
     */
    public static void validatePositiveAmount(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Transaction amount must be greater than zero. Provided: " + amount);
        }
    }
}
