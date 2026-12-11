// Lesson 05 & 06: Inheritance (extends + super) and Polymorphism (Method Overriding)
public class Motorbike extends Vehicle {
    private int engineCC;

    public Motorbike(String vehicleId, String brand, String model, double dailyRate, int engineCC) {
        super(vehicleId, brand, model, dailyRate);
        this.engineCC = engineCC;
    }

    public String getVehicleType() {
        return "Motorbike";
    }

    public String getDetails() {
        return engineCC + " cc";
    }

    // Polymorphism: Motorbike gives a 5% discount for 5 or more days
    public double calculateRentalCost(int days) {
        double total = getDailyRate() * days;
        if (days >= 5) {
            total = total * 0.95;
        }
        return total;
    }

    public int getEngineCC() {
        return engineCC;
    }

    public void setEngineCC(int engineCC) {
        this.engineCC = engineCC;
    }
}
