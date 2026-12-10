// Lesson 05 & 06: Inheritance (extends + super) and Polymorphism (Method Overriding)
public class Car extends Vehicle {
    private int seats;
    private boolean hasAC;

    public Car(String vehicleId, String brand, String model, double dailyRate, int seats, boolean hasAC) {
        super(vehicleId, brand, model, dailyRate);
        this.seats = seats;
        this.hasAC = hasAC;
    }

    @Override
    public String getVehicleType() {
        return "Car";
    }

    @Override
    public String getDetails() {
        return seats + " Seats, AC: " + (hasAC ? "Yes" : "No");
    }

    // Polymorphism: Car adds $5/day if AC is included
    @Override
    public double calculateRentalCost(int days) {
        double total = getDailyRate() * days;
        if (hasAC) {
            total = total + (5.0 * days);
        }
        return total;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public boolean isHasAC() {
        return hasAC;
    }

    public void setHasAC(boolean hasAC) {
        this.hasAC = hasAC;
    }
}
