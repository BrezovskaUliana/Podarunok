package com.app.sweetgift.exception;

/**
 * Виняток, що виникає при помилках валідації
 */
public class ValidationException extends SweetGiftException {
    
    public ValidationException(String message) {
        super(message);
    }
    
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
