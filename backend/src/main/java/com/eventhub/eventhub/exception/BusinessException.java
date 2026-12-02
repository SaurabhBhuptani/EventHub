package com.eventhub.eventhub.exception;

/**
 * Thrown when a domain rule, validation, or state transition is violated (HTTP 400).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
