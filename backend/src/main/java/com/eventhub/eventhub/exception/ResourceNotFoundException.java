package com.eventhub.eventhub.exception;

/**
 * Thrown when a requested domain entity cannot be found (HTTP 404).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
