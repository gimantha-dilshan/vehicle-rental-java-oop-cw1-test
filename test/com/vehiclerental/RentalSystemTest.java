package com.vehiclerental;

import com.vehiclerental.exception.DuplicateEntityException;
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
import com.vehiclerental.persistence.FileDataRepository;
import com.vehiclerental.service.RentalService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Self-contained verification suite for OOP polymorphism, validation, CRUD,
 * rental lifecycle, overdue fees, and file persistence.
 */
public class RentalSystemTest {
    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        testPolymorphicCostCalculation();
        testValidationAndEncapsulation();
        testVehicleAndCustomerCrudWithGuards();
        testRentalLifecycleAndLateFees();
        testPersistenceRoundTrip();

        System.out.println("ALL TESTS PASSED: " + passed + " test groups succeeded.");
    }

    private static void testPolymorphicCostCalculation() throws Exception {
        Vehicle car5 = new Car("V1", "Toyota", "Corolla", 2023, "CAR-100", 50.0, 5, FuelType.PETROL, true);
        Vehicle car7Weekly = new Car("V2", "Mitsubishi", "Montero", 2022, "CAR-200", 80.0, 7, FuelType.DIESEL, true);
        Vehicle vanHeavy = new Van("V3", "Toyota", "HiAce", 2022, "VAN-300", 90.0, 1200.0, 12, true);
        Vehicle bikePerf = new Motorbike("V4", "Yamaha", "MT-03", 2024, "BIK-400", 30.0, 321, true);

        // 3-day 5-seater AC car: (50 + 5) * 3 = 165.0
        assertEquals(165.0, car5.calculateRentalCost(3), "Car 3-day AC pricing");
        // 7-day 7-seater AC car: (80 + 5 + 10) * 7 * 0.90 = 598.50
        assertEquals(598.5, car7Weekly.calculateRentalCost(7), "Car 7-day discount pricing");
        // 2-day commercial heavy van: (90 + 15) * 2 + 20 = 230.0
        assertEquals(230.0, vanHeavy.calculateRentalCost(2), "Van heavy cargo pricing");
        // 5-day 321cc bike with helmet: (30 + 2 + 4) * 5 * 0.95 = 171.0
        assertEquals(171.0, bikePerf.calculateRentalCost(5), "Motorbike 5-day discount pricing");
        passed++;
    }

    private static void testValidationAndEncapsulation() {
        assertThrows(ValidationException.class,
                () -> new Car("V1", "Toyota", "Vitz", 2020, "ABC-1", -10.0, 5, FuelType.PETROL, true),
                "Negative daily rate must fail");

        assertThrows(ValidationException.class,
                () -> new Customer("C1", "John Doe", "123", "0771234567", "bad-email"),
                "Invalid license/email must fail");

        assertThrows(ValidationException.class,
                () -> new Customer("C2", "Jane Doe", "DL-8899", "0771234567", "not-an-email"),
                "Invalid email format must fail");
        passed++;
    }

    private static void testVehicleAndCustomerCrudWithGuards() throws Exception {
        RentalService service = new RentalService(null);
        Car c = new Car("VEH-101", "Honda", "Fit", 2021, "FIT-101", 45.0, 5, FuelType.HYBRID, true);
        service.addVehicle(c);
        assertEquals(1, service.getAllVehicles().size(), "Vehicle added");

        assertThrows(DuplicateEntityException.class,
                () -> service.addVehicle(new Car("VEH-102", "Honda", "Grace", 2021, "FIT-101", 48.0, 5, FuelType.HYBRID, true)),
                "Duplicate registration must be rejected");

        Customer cus = new Customer("CUS-101", "Nimal Jay", "DL-55443", "0779988776", "nimal@example.com");
        service.addCustomer(cus);
        service.updateCustomer("CUS-101", "Nimal Jayasinghe", "DL-55443", "0779988776", "nimal.j@example.com");
        assertEquals("Nimal Jayasinghe", service.getCustomerById("CUS-101").getFullName(), "Customer updated");

        // Rent and verify delete guards
        Rental rental = service.createRental("VEH-101", "CUS-101",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3), PaymentMethod.CARD);
        assertEquals(VehicleStatus.RENTED, c.getStatus(), "Vehicle marked rented");

        assertThrows(VehicleUnavailableException.class,
                () -> service.deleteVehicle("VEH-101"),
                "Cannot delete rented vehicle");
        assertThrows(VehicleUnavailableException.class,
                () -> service.deleteCustomer("CUS-101"),
                "Cannot delete customer with active rental");

        service.cancelRental(rental.getRentalId());
        assertEquals(RentalStatus.CANCELLED, rental.getStatus(), "Rental cancelled");
        assertEquals(VehicleStatus.AVAILABLE, c.getStatus(), "Vehicle released after cancel");

        service.deleteVehicle("VEH-101");
        service.deleteCustomer("CUS-101");
        assertEquals(0, service.getAllVehicles().size(), "Vehicle deleted after release");
        assertEquals(0, service.getAllCustomers().size(), "Customer deleted after cancel");
        passed++;
    }

    private static void testRentalLifecycleAndLateFees() throws Exception {
        RentalService service = new RentalService(null);
        Car car = new Car("VEH-201", "Suzuki", "Swift", 2023, "SWF-201", 40.0, 5, FuelType.PETROL, true);
        Customer cus = new Customer("CUS-201", "Saman Kumara", "DL-77889", "0712233445", "saman@example.com");
        service.addVehicle(car);
        service.addCustomer(cus);

        // 3 days (Dec 1 to Dec 3): (40 + 5) * 3 = 135.0
        Rental r = service.createRental("VEH-201", "CUS-201",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3), PaymentMethod.CASH);
        assertEquals(135.0, r.getBaseCost(), "Base cost calculation");

        // Double booking must fail
        assertThrows(VehicleUnavailableException.class,
                () -> service.createRental("VEH-201", "CUS-201",
                        LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 4), PaymentMethod.CASH),
                "Double booking unavailable vehicle must fail");

        // Return 2 days late (Dec 5): late fee = 2 * 40.0 * 1.5 = 120.0; total = 255.0
        service.returnVehicle(r.getRentalId(), LocalDate.of(2026, 12, 5));
        assertEquals(120.0, r.getLateFee(), "Overdue late fee");
        assertEquals(255.0, r.getTotalCost(), "Total with late fee");
        assertEquals(VehicleStatus.AVAILABLE, car.getStatus(), "Vehicle available after return");
        assertEquals(255.0, service.getTotalRevenue(), "Revenue reflects total paid");
        passed++;
    }

    private static void testPersistenceRoundTrip() throws Exception {
        Path tempFile = Files.createTempFile("rental-test-", ".dat");
        try {
            FileDataRepository repo = new FileDataRepository(tempFile);
            RentalService writer = new RentalService(repo);
            writer.initialize();
            int initialCount = writer.getTotalVehicleCount();
            Car extra = new Car(writer.nextVehicleId(), "Kia", "Picanto", 2024, "KIA-777", 38.0, 4, FuelType.PETROL, true);
            writer.addVehicle(extra);

            RentalService reader = new RentalService(repo);
            reader.initialize();
            assertEquals(initialCount + 1, reader.getTotalVehicleCount(), "Persisted vehicle count matches");
            assertEquals("KIA-777", reader.getVehicleById(extra.getVehicleId()).getRegistrationNumber(),
                    "Persisted vehicle registration matches");
            passed++;
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static void assertThrows(Class<? extends Throwable> expected, ThrowingRunnable action, String message) {
        try {
            action.run();
        } catch (Throwable ex) {
            if (expected.isInstance(ex)) {
                return;
            }
            throw new AssertionError(message + " (expected " + expected.getSimpleName()
                    + ", got " + ex.getClass().getSimpleName() + ": " + ex.getMessage() + ")");
        }
        throw new AssertionError(message + " (no exception thrown)");
    }

    private static void assertEquals(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > 0.001) {
            throw new AssertionError(message + ": expected " + expected + ", got " + actual);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + ": expected " + expected + ", got " + actual);
        }
    }
}
