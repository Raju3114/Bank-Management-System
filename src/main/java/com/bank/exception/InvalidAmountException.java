package com.bank.exception;

/**
 * Custom checked exception thrown when an invalid transaction amount is specified
 * (e.g., negative amounts, zero, or amounts violating maximum deposit thresholds).
 */
public class InvalidAmountException extends Exception {
    
    public InvalidAmountException(String message) {
        super(message);
    }
}
