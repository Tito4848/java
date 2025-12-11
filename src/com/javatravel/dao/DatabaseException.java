package com.javatravel.dao;

/**
 * Custom exception for database-related errors.
 * Wraps SQLException and provides application-specific error handling.
 */
public class DatabaseException extends Exception {
    
    public DatabaseException(String message) {
        super(message);
    }
    
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
