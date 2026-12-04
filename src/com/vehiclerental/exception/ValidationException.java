package com.vehiclerental.exception;

/**
 * Thrown when domain entity attributes or user inputs fail validation rules.
 */
public class ValidationException extends RentalException {
    public ValidationException(String message) {
        super(message);
    }
}
