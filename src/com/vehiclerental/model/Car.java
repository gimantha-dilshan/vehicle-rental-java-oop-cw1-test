package com.vehiclerental.model;

import com.vehiclerental.exception.ValidationException;

import java.io.Serial;

/**
 * Passenger car subtype with seating, fuel type, and air-conditioning options.
 */
public class Car extends Vehicle {
    @Serial
    private static final long serialVersionUID = 1L;

    private int seatingCapacity;
    private FuelType fuelType;
    private boolean hasAirConditioning;

    public Car(String vehicleId, String brand, String model, int year,
               String registrationNumber, double dailyRate,
               int seatingCapacity, FuelType fuelType, boolean hasAirConditioning) throws ValidationException {
        super(vehicleId, brand, model, year, registrationNumber, dailyRate);
        setSeatingCapacity(seatingCapacity);
        setFuelType(fuelType);
        this.hasAirConditioning = hasAirConditioning;
    }

    @Override
    public String getVehicleType() {
        return "Car";
    }

    @Override
    public String getTypeSpecificDetails() {
        return String.format("%d Seats | %s | AC: %s",
                seatingCapacity, fuelType, hasAirConditioning ? "Yes" : "No");
    }

    /**
     * Polymorphic pricing: adds AC ($5/day) and 7+ seat surcharge ($10/day),
     * with a 10% multi-day discount for rentals of 7 days or longer.
     */
    @Override
    public double calculateRentalCost(int days) {
        validateRentalDays(days);
        double total = getDailyRate() * days;
        if (hasAirConditioning) {
            total += 5.0 * days;
        }
        if (seatingCapacity >= 7) {
            total += 10.0 * days;
        }
        if (days >= 7) {
            total *= 0.90;
        }
        return Math.round(total * 100.0) / 100.0;
    }

    public int getSeatingCapacity() {
        return seatingCapacity;
    }

    public void setSeatingCapacity(int seatingCapacity) throws ValidationException {
        if (seatingCapacity < 2 || seatingCapacity > 9) {
            throw new ValidationException("Car seating capacity must be between 2 and 9.");
        }
        this.seatingCapacity = seatingCapacity;
    }

    public FuelType getFuelType() {
        return fuelType;
    }

    public void setFuelType(FuelType fuelType) throws ValidationException {
        if (fuelType == null) {
            throw new ValidationException("Fuel type cannot be null.");
        }
        this.fuelType = fuelType;
    }

    public boolean isHasAirConditioning() {
        return hasAirConditioning;
    }

    public void setHasAirConditioning(boolean hasAirConditioning) {
        this.hasAirConditioning = hasAirConditioning;
    }
}
