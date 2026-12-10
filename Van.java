// Lesson 05 & 06: Inheritance (extends + super) and Polymorphism (Method Overriding)
public class Van extends Vehicle {
    private double cargoCapacityKg;

    public Van(String vehicleId, String brand, String model, double dailyRate, double cargoCapacityKg) {
        super(vehicleId, brand, model, dailyRate);
        this.cargoCapacityKg = cargoCapacityKg;
    }

    @Override
    public String getVehicleType() {
        return "Van";
    }

    @Override
    public String getDetails() {
        return "Cargo: " + cargoCapacityKg + " kg";
    }

    // Polymorphism: Van adds a $10/day insurance fee
    @Override
    public double calculateRentalCost(int days) {
        return (getDailyRate() + 10.0) * days;
    }

    public double getCargoCapacityKg() {
        return cargoCapacityKg;
    }

    public void setCargoCapacityKg(double cargoCapacityKg) {
        this.cargoCapacityKg = cargoCapacityKg;
    }
}
