// Lesson 03 & 06: Encapsulation + Abstraction (Abstract Class)
public abstract class Vehicle {
    private String vehicleId;
    private String brand;
    private String model;
    private double dailyRate;
    private String status; // "Available" or "Rented"

    public Vehicle(String vehicleId, String brand, String model, double dailyRate) {
        this.vehicleId = vehicleId;
        this.brand = brand;
        this.model = model;
        this.dailyRate = dailyRate;
        this.status = "Available";
    }

    // Abstract methods: subclasses MUST override these
    public abstract double calculateRentalCost(int days);
    public abstract String getVehicleType();
    public abstract String getDetails();

    // Getters and Setters (Encapsulation)
    public String getVehicleId() {
        return vehicleId;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double dailyRate) {
        if (dailyRate > 0) {
            this.dailyRate = dailyRate;
        }
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return vehicleId + " - " + brand + " " + model + " ($" + dailyRate + "/day)";
    }
}
