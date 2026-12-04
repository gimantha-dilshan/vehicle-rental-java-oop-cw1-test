package com.vehiclerental.model;

import com.vehiclerental.exception.ValidationException;

import java.io.Serial;

/**
 * Commercial or utility van subtype with cargo capacity and permit tracking.
 */
public class Van extends Vehicle {
    @Serial
    private static final long serialVersionUID = 1L;

    private double cargoCapacityKg;
    private int passengerCapacity;
    private boolean requiresCommercialPermit;

    public Van(String vehicleId, String brand, String model, int year,
               String registrationNumber, double dailyRate,
               double cargoCapacityKg, int passengerCapacity, boolean requiresCommercialPermit) throws ValidationException {
        super(vehicleId, brand, model, year, registrationNumber, dailyRate);
        setCargoCapacityKg(cargoCapacityKg);
        setPassengerCapacity(passengerCapacity);
        this.requiresCommercialPermit = requiresCommercialPermit;
    }

    @Override
    public String getVehicleType() {
        return "Van";
    }

    @Override
    public String getTypeSpecificDetails() {
        return String.format("%.0f kg Cargo | %d Seats | Permit: %s",
                cargoCapacityKg, passengerCapacity, requiresCommercialPermit ? "Required" : "Standard");
    }

    /**
     * Polymorphic pricing: adds daily insurance/permit fee ($15/day if commercial permit,
     * otherwise $8/day) plus a $20 flat heavy-cargo handling fee above 1,000 kg.
     */
    @Override
    public double calculateRentalCost(int days) {
        validateRentalDays(days);
        double insurancePerDay = requiresCommercialPermit ? 15.0 : 8.0;
        double total = (getDailyRate() + insurancePerDay) * days;
        if (cargoCapacityKg > 1000.0) {
            total += 20.0;
        }
        return Math.round(total * 100.0) / 100.0;
    }

    public double getCargoCapacityKg() {
        return cargoCapacityKg;
    }

    public void setCargoCapacityKg(double cargoCapacityKg) throws ValidationException {
        if (cargoCapacityKg <= 0 || cargoCapacityKg > 10000) {
            throw new ValidationException("Cargo capacity must be between 1 and 10,000 kg.");
        }
        this.cargoCapacityKg = cargoCapacityKg;
    }

    public int getPassengerCapacity() {
        return passengerCapacity;
    }

    public void setPassengerCapacity(int passengerCapacity) throws ValidationException {
        if (passengerCapacity < 2 || passengerCapacity > 18) {
            throw new ValidationException("Van passenger capacity must be between 2 and 18.");
        }
        this.passengerCapacity = passengerCapacity;
    }

    public boolean isRequiresCommercialPermit() {
        return requiresCommercialPermit;
    }

    public void setRequiresCommercialPermit(boolean requiresCommercialPermit) {
        this.requiresCommercialPermit = requiresCommercialPermit;
    }
}
