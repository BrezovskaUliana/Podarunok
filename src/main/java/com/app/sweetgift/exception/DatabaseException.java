package com.app.sweetgift.exception;

/**
 * Виняток, що виникає при помилках операцій з базою даних
 */
public class DatabaseException extends SweetGiftException {
    
    public DatabaseException(String message) {
        super(message);
    }
    
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
