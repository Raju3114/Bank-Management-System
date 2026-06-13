package com.bank.util;

import java.util.Random;

/**
 * Utility class to generate unique 12-digit account numbers.
 * Simulates real-world systems by using prefixes:
 * - '1001' for Savings Accounts
 * - '1002' for Current Accounts
 * Appends 8 random digits to complete the 12-digit account number.
 */
public class AccountNumberGenerator {

    private static final String SAVINGS_PREFIX = "1001";
    private static final String CURRENT_PREFIX = "1002";
    private static final Random random = new Random();

    private AccountNumberGenerator() {}

    /**
     * Generates a 12-digit Savings Account number starting with '1001'.
     */
    public static String generateSavingsAccountNumber() {
        return generateNumber(SAVINGS_PREFIX);
    }

    /**
     * Generates a 12-digit Current Account number starting with '1002'.
     */
    public static String generateCurrentAccountNumber() {
        return generateNumber(CURRENT_PREFIX);
    }

    private static String generateNumber(String prefix) {
        // Generate a random 8-digit number
        // 10000000 to 99999999
        int num = 10000000 + random.nextInt(90000000);
        return prefix + num;
    }
}
