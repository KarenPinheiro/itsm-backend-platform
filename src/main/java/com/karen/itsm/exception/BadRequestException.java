package com.karen.itsm.exception;

// Thrown for invalid input that isn't caught by bean validation
// (e.g. business-rule violations like "username already taken").
// Mapped to HTTP 400 in GlobalExceptionHandler.
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}