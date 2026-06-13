package com.bank.exception;

/**
 * Custom checked exception thrown when a requested Account is not found in the database.
 * Enforces compile-time handling for account queries that return empty records.
 */
public class AccountNotFoundException extends Exception {
    
    public AccountNotFoundException(String message) {
        super(message);
    }
    
    public AccountNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
