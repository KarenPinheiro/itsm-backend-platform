package com.karen.itsm.exception;

// Thrown whenever a lookup by ID fails. Mapped to HTTP 404 in
// GlobalExceptionHandler, instead of leaking a 500 + stack trace.
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}