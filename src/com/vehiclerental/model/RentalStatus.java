package com.vehiclerental.model;

/**
 * Lifecycle status of a customer rental transaction.
 */
public enum RentalStatus {
    ACTIVE("Active"),
    RETURNED("Returned"),
    CANCELLED("Cancelled");

    private final String displayName;

    RentalStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
