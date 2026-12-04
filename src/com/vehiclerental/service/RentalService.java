package com.vehiclerental.service;

import com.vehiclerental.exception.DuplicateEntityException;
import com.vehiclerental.exception.EntityNotFoundException;
import com.vehiclerental.exception.RentalException;
import com.vehiclerental.exception.ValidationException;
import com.vehiclerental.exception.VehicleUnavailableException;
import com.vehiclerental.model.Car;
import com.vehiclerental.model.Customer;
import com.vehiclerental.model.FuelType;
import com.vehiclerental.model.Motorbike;
import com.vehiclerental.model.PaymentMethod;
import com.vehiclerental.model.Rental;
import com.vehiclerental.model.RentalStatus;
import com.vehiclerental.model.Van;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleStatus;
import com.vehiclerental.persistence.DataRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Central application service coordinating fleet, customer, and rental CRUD operations,
 * business rule validation, revenue reporting, and persistence.
 */
public class RentalService {
    private final DataRepository repository;
    private final List<Vehicle> vehicles = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();
    private final List<Rental> rentals = new ArrayList<>();

    private int vehicleSeq = 1;
    private int customerSeq = 1;
    private int rentalSeq = 1;

    public RentalService(DataRepository repository) {
        this.repository = repository;
    }

    /**
     * Loads persisted data if present, or seeds realistic sample records on first run.
     */
    public void initialize() throws RentalException {
        if (repository != null && repository.exists()) {
            try {
                DataRepository.RentalSnapshot snapshot = repository.load();
                vehicles.clear();
                customers.clear();
                rentals.clear();
                vehicles.addAll(snapshot.getVehicles());
                customers.addAll(snapshot.getCustomers());
                rentals.addAll(snapshot.getRentals());
                this.vehicleSeq = snapshot.getVehicleSeq();
                this.customerSeq = snapshot.getCustomerSeq();
                this.rentalSeq = snapshot.getRentalSeq();
                return;
            } catch (IOException | ClassNotFoundException e) {
                throw new RentalException("Failed to load saved data: " + e.getMessage(), e);
            }
        }
        seedInitialData();
        saveQuietly();
    }

    public void save() throws RentalException {
        if (repository == null) {
            return;
        }
        try {
            repository.save(new DataRepository.RentalSnapshot(
                    new ArrayList<>(vehicles),
                    new ArrayList<>(customers),
                    new ArrayList<>(rentals),
                    vehicleSeq,
                    customerSeq,
                    rentalSeq
            ));
        } catch (IOException e) {
            throw new RentalException("Failed to save application data: " + e.getMessage(), e);
        }
    }

    private void saveQuietly() {
        try {
            save();
        } catch (RentalException ignored) {
            // Persistence failures are surfaced explicitly when saving from user actions.
        }
    }

    public String nextVehicleId() {
        String id;
        do {
            id = String.format("VEH-%03d", vehicleSeq++);
        } while (findVehicleOrNull(id) != null);
        return id;
    }

    public String nextCustomerId() {
        String id;
        do {
            id = String.format("CUS-%03d", customerSeq++);
        } while (findCustomerOrNull(id) != null);
        return id;
    }

    public String nextRentalId() {
        String id;
        do {
            id = String.format("RNT-%03d", rentalSeq++);
        } while (findRentalOrNull(id) != null);
        return id;
    }

    // ==================== VEHICLE CRUD ====================

    public void addVehicle(Vehicle vehicle) throws RentalException {
        if (vehicle == null) {
            throw new ValidationException("Vehicle cannot be null.");
        }
        if (findVehicleOrNull(vehicle.getVehicleId()) != null) {
            throw new DuplicateEntityException("Vehicle ID already exists: " + vehicle.getVehicleId());
        }
        for (Vehicle existing : vehicles) {
            if (existing.getRegistrationNumber().equalsIgnoreCase(vehicle.getRegistrationNumber())) {
                throw new DuplicateEntityException(
                        "A vehicle with registration number " + vehicle.getRegistrationNumber() + " already exists.");
            }
        }
        vehicles.add(vehicle);
        save();
    }

    public void updateVehicle(Vehicle updated) throws RentalException {
        if (updated == null) {
            throw new ValidationException("Vehicle cannot be null.");
        }
        Vehicle existing = getVehicleById(updated.getVehicleId());
        for (Vehicle other : vehicles) {
            if (!other.getVehicleId().equals(updated.getVehicleId())
                    && other.getRegistrationNumber().equalsIgnoreCase(updated.getRegistrationNumber())) {
                throw new DuplicateEntityException(
                        "Registration number " + updated.getRegistrationNumber() + " is used by another vehicle.");
            }
        }
        int idx = vehicles.indexOf(existing);
        vehicles.set(idx, updated);
        save();
    }

    public void setVehicleStatus(String vehicleId, VehicleStatus newStatus) throws RentalException {
        Vehicle vehicle = getVehicleById(vehicleId);
        if (vehicle.getStatus() == VehicleStatus.RENTED && newStatus != VehicleStatus.RENTED) {
            throw new VehicleUnavailableException("Cannot change status manually while vehicle is actively rented.");
        }
        vehicle.setStatus(newStatus);
        save();
    }

    public void deleteVehicle(String vehicleId) throws RentalException {
        Vehicle vehicle = getVehicleById(vehicleId);
        if (vehicle.getStatus() == VehicleStatus.RENTED) {
            throw new VehicleUnavailableException("Cannot delete a vehicle that is currently rented.");
        }
        boolean hasActiveRental = rentals.stream()
                .anyMatch(r -> r.getVehicle().getVehicleId().equals(vehicleId) && r.getStatus() == RentalStatus.ACTIVE);
        if (hasActiveRental) {
            throw new VehicleUnavailableException("Cannot delete vehicle with active rental records.");
        }
        vehicles.remove(vehicle);
        save();
    }

    public Vehicle getVehicleById(String vehicleId) throws EntityNotFoundException {
        Vehicle v = findVehicleOrNull(vehicleId);
        if (v == null) {
            throw new EntityNotFoundException("Vehicle not found: " + vehicleId);
        }
        return v;
    }

    private Vehicle findVehicleOrNull(String vehicleId) {
        return vehicles.stream()
                .filter(v -> v.getVehicleId().equalsIgnoreCase(vehicleId))
                .findFirst()
                .orElse(null);
    }

    public List<Vehicle> getAllVehicles() {
        return Collections.unmodifiableList(vehicles);
    }

    public List<Vehicle> getAvailableVehicles() {
        return vehicles.stream().filter(Vehicle::isAvailable).toList();
    }

    public List<Vehicle> searchVehicles(String query, String typeFilter, VehicleStatus statusFilter) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return vehicles.stream().filter(v -> {
            boolean matchesType = typeFilter == null || typeFilter.equals("All")
                    || v.getVehicleType().equalsIgnoreCase(typeFilter);
            boolean matchesStatus = statusFilter == null || v.getStatus() == statusFilter;
            boolean matchesQuery = q.isEmpty()
                    || v.getVehicleId().toLowerCase(Locale.ROOT).contains(q)
                    || v.getBrand().toLowerCase(Locale.ROOT).contains(q)
                    || v.getModel().toLowerCase(Locale.ROOT).contains(q)
                    || v.getRegistrationNumber().toLowerCase(Locale.ROOT).contains(q);
            return matchesType && matchesStatus && matchesQuery;
        }).toList();
    }

    // ==================== CUSTOMER CRUD ====================

    public void addCustomer(Customer customer) throws RentalException {
        if (customer == null) {
            throw new ValidationException("Customer cannot be null.");
        }
        if (findCustomerOrNull(customer.getCustomerId()) != null) {
            throw new DuplicateEntityException("Customer ID already exists: " + customer.getCustomerId());
        }
        for (Customer existing : customers) {
            if (existing.getDriverLicenseNumber().equalsIgnoreCase(customer.getDriverLicenseNumber())) {
                throw new DuplicateEntityException(
                        "Driver license " + customer.getDriverLicenseNumber() + " is already registered.");
            }
        }
        customers.add(customer);
        save();
    }

    public void updateCustomer(String customerId, String fullName, String licenseNo,
                               String phone, String email) throws RentalException {
        Customer customer = getCustomerById(customerId);
        for (Customer other : customers) {
            if (!other.getCustomerId().equals(customerId)
                    && other.getDriverLicenseNumber().equalsIgnoreCase(licenseNo.trim())) {
                throw new DuplicateEntityException(
                        "Driver license " + licenseNo.trim().toUpperCase() + " belongs to another customer.");
            }
        }
        customer.setFullName(fullName);
        customer.setDriverLicenseNumber(licenseNo);
        customer.setPhoneNumber(phone);
        customer.setEmail(email);
        save();
    }

    public void deleteCustomer(String customerId) throws RentalException {
        Customer customer = getCustomerById(customerId);
        boolean hasActiveRental = rentals.stream()
                .anyMatch(r -> r.getCustomer().getCustomerId().equals(customerId)
                        && r.getStatus() == RentalStatus.ACTIVE);
        if (hasActiveRental) {
            throw new VehicleUnavailableException("Cannot delete a customer with active rentals.");
        }
        customers.remove(customer);
        save();
    }

    public Customer getCustomerById(String customerId) throws EntityNotFoundException {
        Customer c = findCustomerOrNull(customerId);
        if (c == null) {
            throw new EntityNotFoundException("Customer not found: " + customerId);
        }
        return c;
    }

    private Customer findCustomerOrNull(String customerId) {
        return customers.stream()
                .filter(c -> c.getCustomerId().equalsIgnoreCase(customerId))
                .findFirst()
                .orElse(null);
    }

    public List<Customer> getAllCustomers() {
        return Collections.unmodifiableList(customers);
    }

    public List<Customer> searchCustomers(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) {
            return getAllCustomers();
        }
        return customers.stream().filter(c ->
                c.getCustomerId().toLowerCase(Locale.ROOT).contains(q)
                        || c.getFullName().toLowerCase(Locale.ROOT).contains(q)
                        || c.getDriverLicenseNumber().toLowerCase(Locale.ROOT).contains(q)
                        || c.getPhoneNumber().toLowerCase(Locale.ROOT).contains(q)
                        || c.getEmail().toLowerCase(Locale.ROOT).contains(q)
        ).toList();
    }

    // ==================== RENTAL LIFECYCLE ====================

    public Rental createRental(String vehicleId, String customerId,
                               LocalDate startDate, LocalDate endDate,
                               PaymentMethod paymentMethod) throws RentalException {
        Vehicle vehicle = getVehicleById(vehicleId);
        Customer customer = getCustomerById(customerId);
        if (!vehicle.isAvailable()) {
            throw new VehicleUnavailableException(
                    "Vehicle " + vehicle.getDisplayName() + " is currently " + vehicle.getStatus() + ".");
        }

        String rentalId = nextRentalId();
        String paymentId = "PAY-" + rentalId.substring(4);
        Rental rental = new Rental(rentalId, vehicle, customer, startDate, endDate, paymentId, paymentMethod);
        vehicle.setStatus(VehicleStatus.RENTED);
        rentals.add(rental);
        save();
        return rental;
    }

    public Rental returnVehicle(String rentalId, LocalDate actualReturnDate) throws RentalException {
        Rental rental = getRentalById(rentalId);
        rental.markReturned(actualReturnDate);
        rental.getVehicle().setStatus(VehicleStatus.AVAILABLE);
        save();
        return rental;
    }

    public Rental cancelRental(String rentalId) throws RentalException {
        Rental rental = getRentalById(rentalId);
        rental.markCancelled();
        rental.getVehicle().setStatus(VehicleStatus.AVAILABLE);
        save();
        return rental;
    }

    public Rental getRentalById(String rentalId) throws EntityNotFoundException {
        Rental r = findRentalOrNull(rentalId);
        if (r == null) {
            throw new EntityNotFoundException("Rental record not found: " + rentalId);
        }
        return r;
    }

    private Rental findRentalOrNull(String rentalId) {
        return rentals.stream()
                .filter(r -> r.getRentalId().equalsIgnoreCase(rentalId))
                .findFirst()
                .orElse(null);
    }

    public List<Rental> getAllRentals() {
        return Collections.unmodifiableList(rentals);
    }

    public List<Rental> searchRentals(String query, RentalStatus statusFilter) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return rentals.stream().filter(r -> {
            boolean matchesStatus = statusFilter == null || r.getStatus() == statusFilter;
            boolean matchesQuery = q.isEmpty()
                    || r.getRentalId().toLowerCase(Locale.ROOT).contains(q)
                    || r.getCustomer().getFullName().toLowerCase(Locale.ROOT).contains(q)
                    || r.getVehicle().getDisplayName().toLowerCase(Locale.ROOT).contains(q);
            return matchesStatus && matchesQuery;
        }).toList();
    }

    // ==================== DASHBOARD METRICS ====================

    public int getTotalVehicleCount() {
        return vehicles.size();
    }

    public long getAvailableVehicleCount() {
        return vehicles.stream().filter(Vehicle::isAvailable).count();
    }

    public long getActiveRentalCount() {
        return rentals.stream().filter(r -> r.getStatus() == RentalStatus.ACTIVE).count();
    }

    public double getTotalRevenue() {
        return Math.round(rentals.stream()
                .filter(r -> r.getStatus() != RentalStatus.CANCELLED)
                .mapToDouble(Rental::getTotalCost)
                .sum() * 100.0) / 100.0;
    }

    // ==================== SAMPLE SEED DATA ====================

    private void seedInitialData() throws RentalException {
        Car car1 = new Car(nextVehicleId(), "Toyota", "Corolla", 2023, "CAB-4521", 55.0, 5, FuelType.HYBRID, true);
        Car car2 = new Car(nextVehicleId(), "Honda", "Civic", 2022, "KDH-7890", 60.0, 5, FuelType.PETROL, true);
        Car car3 = new Car(nextVehicleId(), "Mitsubishi", "Montero", 2021, "WP-9912", 85.0, 7, FuelType.DIESEL, true);
        Van van1 = new Van(nextVehicleId(), "Toyota", "HiAce", 2022, "VAN-3104", 95.0, 1200.0, 12, true);
        Van van2 = new Van(nextVehicleId(), "Nissan", "Caravan", 2020, "VAN-1188", 80.0, 850.0, 9, false);
        Motorbike bike1 = new Motorbike(nextVehicleId(), "Yamaha", "MT-03", 2024, "BIK-5040", 30.0, 321, true);
        Motorbike bike2 = new Motorbike(nextVehicleId(), "Honda", "PCX 160", 2023, "BIK-2091", 22.0, 160, true);

        vehicles.add(car1);
        vehicles.add(car2);
        vehicles.add(car3);
        vehicles.add(van1);
        vehicles.add(van2);
        vehicles.add(bike1);
        vehicles.add(bike2);

        Customer c1 = new Customer(nextCustomerId(), "Kasun Perera", "DL-9941201", "+94 77 412 8890", "kasun.perera@email.com");
        Customer c2 = new Customer(nextCustomerId(), "Nimali Silva", "DL-8820345", "+94 71 553 1024", "nimali.silva@email.com");
        Customer c3 = new Customer(nextCustomerId(), "Amal Fernando", "DL-7719402", "+94 76 908 4412", "amal.fernando@email.com");
        customers.add(c1);
        customers.add(c2);
        customers.add(c3);

        // One completed historical rental and one active rental for immediate demo visibility
        LocalDate today = LocalDate.now();
        Rental r1 = new Rental(nextRentalId(), car2, c2, today.minusDays(6), today.minusDays(3), "PAY-001", PaymentMethod.CARD);
        r1.markReturned(today.minusDays(3));
        rentals.add(r1);

        Rental r2 = new Rental(nextRentalId(), car1, c1, today.minusDays(1), today.plusDays(2), "PAY-002", PaymentMethod.CASH);
        car1.setStatus(VehicleStatus.RENTED);
        rentals.add(r2);
    }
}
