package com.eventhub.eventhub.exception;

/**
 * Thrown when authentication fails or no valid session is present (HTTP 401).
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
