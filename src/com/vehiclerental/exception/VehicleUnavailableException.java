package com.vehiclerental.exception;

/**
 * Thrown when attempting to rent or delete a vehicle that is unavailable or currently rented.
 */
public class VehicleUnavailableException extends RentalException {
    public VehicleUnavailableException(String message) {
        super(message);
    }
}
