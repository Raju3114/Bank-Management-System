package com.bank.exception;

/**
 * Custom runtime (unchecked) exception used to wrap low-level SQLExceptions.
 * By wrapping SQLExceptions, we avoid polluting business service interfaces
 * with JDBC-specific Exception signatures (adhering to the SOLID Dependency Inversion Principle).
 */
public class DatabaseException extends RuntimeException {
    
    public DatabaseException(String message) {
        super(message);
    }
    
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
