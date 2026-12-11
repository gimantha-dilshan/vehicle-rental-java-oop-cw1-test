import java.util.ArrayList;

// Manages Vehicles, Customers, and Rentals using ArrayLists and simple loops
public class RentalManager {
    private ArrayList<Vehicle> vehicles = new ArrayList<>();
    private ArrayList<Customer> customers = new ArrayList<>();
    private ArrayList<Rental> rentals = new ArrayList<>();
    private int rentalCounter = 1;

    public RentalManager() {
        loadSampleData();
    }

    private void loadSampleData() {
        vehicles.add(new Car("V001", "Toyota", "Corolla", 50.0, 5, true));
        vehicles.add(new Van("V002", "Toyota", "HiAce", 85.0, 1200.0));
        vehicles.add(new Motorbike("V003", "Yamaha", "MT-03", 30.0, 321));

        customers.add(new Customer("C001", "Kasun Perera", "0771234567", "DL-1001"));
        customers.add(new Customer("C002", "Nimali Silva", "0719876543", "DL-1002"));
    }

    // --- VEHICLE CRUD ---
    public boolean addVehicle(Vehicle v) {
        if (searchVehicle(v.getVehicleId()) != null) {
            return false; // Duplicate ID
        }
        vehicles.add(v);
        return true;
    }

    public ArrayList<Vehicle> getVehicles() {
        return vehicles;
    }

    // Lesson 06: Method Overloading (same method name, different parameters)
    public Vehicle searchVehicle(String vehicleId) {
        for (int i = 0; i < vehicles.size(); i++) {
            Vehicle v = vehicles.get(i);
            if (v.getVehicleId().equalsIgnoreCase(vehicleId)) {
                return v;
            }
        }
        return null;
    }

    // Overloaded searchVehicle by brand and type
    public ArrayList<Vehicle> searchVehicle(String brand, String type) {
        ArrayList<Vehicle> result = new ArrayList<>();
        for (int i = 0; i < vehicles.size(); i++) {
            Vehicle v = vehicles.get(i);
            if (v.getBrand().equalsIgnoreCase(brand) && v.getVehicleType().equalsIgnoreCase(type)) {
                result.add(v);
            }
        }
        return result;
    }

    public boolean deleteVehicle(String vehicleId) {
        Vehicle v = searchVehicle(vehicleId);
        if (v != null && v.getStatus().equals("Available")) {
            vehicles.remove(v);
            return true;
        }
        return false;
    }

    // --- CUSTOMER CRUD ---
    public boolean addCustomer(Customer c) {
        if (searchCustomer(c.getCustomerId()) != null) {
            return false;
        }
        customers.add(c);
        return true;
    }

    public ArrayList<Customer> getCustomers() {
        return customers;
    }

    public Customer searchCustomer(String customerId) {
        for (int i = 0; i < customers.size(); i++) {
            Customer c = customers.get(i);
            if (c.getCustomerId().equalsIgnoreCase(customerId)) {
                return c;
            }
        }
        return null;
    }

    public boolean deleteCustomer(String customerId) {
        Customer c = searchCustomer(customerId);
        if (c == null) {
            return false;
        }
        for (int i = 0; i < rentals.size(); i++) {
            Rental r = rentals.get(i);
            if (r.getCustomer().getCustomerId().equalsIgnoreCase(customerId)
                    && r.getStatus().equals("Active")) {
                return false; // Cannot delete customer with active rental
            }
        }
        customers.remove(c);
        return true;
    }

    // --- RENTAL OPERATIONS ---
    public Rental rentVehicle(String vehicleId, String customerId, int days) {
        Vehicle v = searchVehicle(vehicleId);
        Customer c = searchCustomer(customerId);

        if (v == null || c == null || days <= 0) {
            return null;
        }
        if (!v.getStatus().equals("Available")) {
            return null;
        }

        String rentalId = "R" + String.format("%03d", rentalCounter++);
        Rental rental = new Rental(rentalId, v, c, days);
        v.setStatus("Rented");
        rentals.add(rental);
        return rental;
    }

    public boolean returnVehicle(String rentalId) {
        for (int i = 0; i < rentals.size(); i++) {
            Rental r = rentals.get(i);
            if (r.getRentalId().equalsIgnoreCase(rentalId) && r.getStatus().equals("Active")) {
                r.setStatus("Returned");
                r.getVehicle().setStatus("Available");
                return true;
            }
        }
        return false;
    }

    public ArrayList<Rental> getRentals() {
        return rentals;
    }
}
