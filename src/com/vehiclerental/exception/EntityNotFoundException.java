package com.vehiclerental.exception;

/**
 * Thrown when a requested vehicle, customer, or rental record cannot be found.
 */
public class EntityNotFoundException extends RentalException {
    public EntityNotFoundException(String message) {
        super(message);
    }
}
