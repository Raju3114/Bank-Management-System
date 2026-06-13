package com.bank.exception;

/**
 * Custom checked exception thrown when a requested Customer is not found in the database.
 * Utilizing a checked exception forces the application logic (Service/UI) to explicitly
 * handle the case where a search or operation is performed on a non-existent customer.
 */
public class CustomerNotFoundException extends Exception {
    
    public CustomerNotFoundException(String message) {
        super(message);
    }
    
    public CustomerNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
