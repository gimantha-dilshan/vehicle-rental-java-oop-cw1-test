package com.vehiclerental.exception;

/**
 * Thrown when adding a record with a duplicate unique identifier or registration number.
 */
public class DuplicateEntityException extends RentalException {
    public DuplicateEntityException(String message) {
        super(message);
    }
}
