package com.app.sweetgift.exception;

/**
 * Базове виняткове положення додатку Sweet Gift
 */
public class SweetGiftException extends RuntimeException {
    
    public SweetGiftException(String message) {
        super(message);
    }
    
    public SweetGiftException(String message, Throwable cause) {
        super(message, cause);
    }
}
