package com.vehiclerental.model;

import com.vehiclerental.exception.ValidationException;

import java.io.Serial;

/**
 * Two-wheeler motorbike subtype with engine displacement and helmet accessory tracking.
 */
public class Motorbike extends Vehicle {
    @Serial
    private static final long serialVersionUID = 1L;

    private int engineCC;
    private boolean helmetIncluded;

    public Motorbike(String vehicleId, String brand, String model, int year,
                     String registrationNumber, double dailyRate,
                     int engineCC, boolean helmetIncluded) throws ValidationException {
        super(vehicleId, brand, model, year, registrationNumber, dailyRate);
        setEngineCC(engineCC);
        this.helmetIncluded = helmetIncluded;
    }

    @Override
    public String getVehicleType() {
        return "Motorbike";
    }

    @Override
    public String getTypeSpecificDetails() {
        return String.format("%d cc | Helmet: %s",
                engineCC, helmetIncluded ? "Included" : "Not Included");
    }

    /**
     * Polymorphic pricing: adds optional helmet fee ($2/day) and performance surcharge ($4/day
     * for 250cc+), with a 5% discount for rentals of 5 days or longer.
     */
    @Override
    public double calculateRentalCost(int days) {
        validateRentalDays(days);
        double total = getDailyRate() * days;
        if (helmetIncluded) {
            total += 2.0 * days;
        }
        if (engineCC >= 250) {
            total += 4.0 * days;
        }
        if (days >= 5) {
            total *= 0.95;
        }
        return Math.round(total * 100.0) / 100.0;
    }

    public int getEngineCC() {
        return engineCC;
    }

    public void setEngineCC(int engineCC) throws ValidationException {
        if (engineCC < 50 || engineCC > 2500) {
            throw new ValidationException("Engine displacement must be between 50cc and 2500cc.");
        }
        this.engineCC = engineCC;
    }

    public boolean isHelmetIncluded() {
        return helmetIncluded;
    }

    public void setHelmetIncluded(boolean helmetIncluded) {
        this.helmetIncluded = helmetIncluded;
    }
}
