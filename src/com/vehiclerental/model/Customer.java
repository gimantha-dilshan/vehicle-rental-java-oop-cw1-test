package com.vehiclerental.model;

import com.vehiclerental.exception.ValidationException;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a registered customer eligible to rent vehicles.
 */
public class Customer implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String customerId;
    private String fullName;
    private String driverLicenseNumber;
    private String phoneNumber;
    private String email;

    public Customer(String customerId, String fullName, String driverLicenseNumber,
                    String phoneNumber, String email) throws ValidationException {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new ValidationException("Customer ID cannot be blank.");
        }
        this.customerId = customerId.trim();
        setFullName(fullName);
        setDriverLicenseNumber(driverLicenseNumber);
        setPhoneNumber(phoneNumber);
        setEmail(email);
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) throws ValidationException {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new ValidationException("Full name cannot be blank.");
        }
        this.fullName = fullName.trim();
    }

    public String getDriverLicenseNumber() {
        return driverLicenseNumber;
    }

    public void setDriverLicenseNumber(String driverLicenseNumber) throws ValidationException {
        if (driverLicenseNumber == null || driverLicenseNumber.trim().length() < 4) {
            throw new ValidationException("Driver license number must be at least 4 characters.");
        }
        this.driverLicenseNumber = driverLicenseNumber.trim().toUpperCase();
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) throws ValidationException {
        if (phoneNumber == null || !phoneNumber.trim().matches("[+0-9\\-\\s]{7,20}")) {
            throw new ValidationException("Phone number must contain 7-20 valid digits or separators.");
        }
        this.phoneNumber = phoneNumber.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws ValidationException {
        if (email == null || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidationException("Email address format is invalid.");
        }
        this.email = email.trim();
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (Lic: %s)", customerId, fullName, driverLicenseNumber);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer other)) return false;
        return Objects.equals(customerId, other.customerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerId);
    }
}
