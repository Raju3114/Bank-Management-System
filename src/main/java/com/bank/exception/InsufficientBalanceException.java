package com.bank.exception;

/**
 * Custom checked exception thrown when a withdrawal or transfer transaction fails
 * due to insufficient funds (e.g., violating savings minimum balance or current overdraft limits).
 */
public class InsufficientBalanceException extends Exception {
    
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
