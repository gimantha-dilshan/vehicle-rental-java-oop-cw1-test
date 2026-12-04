package com.vehiclerental.model;

import com.vehiclerental.exception.ValidationException;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Abstract base class representing a rentable vehicle in the fleet.
 * Demonstrates abstraction, encapsulation, and polymorphic pricing via {@link Billable}.
 */
public abstract class Vehicle implements Billable, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String vehicleId;
    private String brand;
    private String model;
    private int year;
    private String registrationNumber;
    private double dailyRate;
    private VehicleStatus status;

    protected Vehicle(String vehicleId, String brand, String model, int year,
                      String registrationNumber, double dailyRate) throws ValidationException {
        this.vehicleId = requireNonBlank(vehicleId, "Vehicle ID");
        setBrand(brand);
        setModel(model);
        setYear(year);
        setRegistrationNumber(registrationNumber);
        setDailyRate(dailyRate);
        this.status = VehicleStatus.AVAILABLE;
    }

    protected static String requireNonBlank(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be blank.");
        }
        return value.trim();
    }

    protected static void validateRentalDays(int days) {
        if (days <= 0) {
            throw new IllegalArgumentException("Rental duration must be at least 1 day.");
        }
    }

    public abstract String getVehicleType();

    public abstract String getTypeSpecificDetails();

    public String getVehicleId() {
        return vehicleId;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) throws ValidationException {
        this.brand = requireNonBlank(brand, "Brand");
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) throws ValidationException {
        this.model = requireNonBlank(model, "Model");
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) throws ValidationException {
        if (year < 1980 || year > 2030) {
            throw new ValidationException("Year must be between 1980 and 2030.");
        }
        this.year = year;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) throws ValidationException {
        this.registrationNumber = requireNonBlank(registrationNumber, "Registration number").toUpperCase();
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double dailyRate) throws ValidationException {
        if (dailyRate <= 0) {
            throw new ValidationException("Daily rate must be greater than zero.");
        }
        this.dailyRate = dailyRate;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public void setStatus(VehicleStatus status) throws ValidationException {
        if (status == null) {
            throw new ValidationException("Vehicle status cannot be null.");
        }
        this.status = status;
    }

    public boolean isAvailable() {
        return status == VehicleStatus.AVAILABLE;
    }

    public String getDisplayName() {
        return brand + " " + model + " (" + registrationNumber + ")";
    }

    @Override
    public String toString() {
        return String.format("[%s] %s %s %d (%s) - $%.2f/day [%s]",
                vehicleId, brand, model, year, registrationNumber, dailyRate, status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicle other)) return false;
        return Objects.equals(vehicleId, other.vehicleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicleId);
    }
}
