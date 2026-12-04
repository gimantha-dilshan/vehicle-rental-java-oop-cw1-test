package com.vehiclerental.persistence;

import com.vehiclerental.model.Customer;
import com.vehiclerental.model.Rental;
import com.vehiclerental.model.Vehicle;

import java.io.IOException;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * Persistence contract for saving and loading the application's domain state.
 */
public interface DataRepository {

    void save(RentalSnapshot snapshot) throws IOException;

    RentalSnapshot load() throws IOException, ClassNotFoundException;

    boolean exists();

    /**
     * Serializable container holding all persisted collections and ID sequence counters.
     */
    class RentalSnapshot implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private final List<Vehicle> vehicles;
        private final List<Customer> customers;
        private final List<Rental> rentals;
        private final int vehicleSeq;
        private final int customerSeq;
        private final int rentalSeq;

        public RentalSnapshot(List<Vehicle> vehicles, List<Customer> customers, List<Rental> rentals,
                              int vehicleSeq, int customerSeq, int rentalSeq) {
            this.vehicles = vehicles;
            this.customers = customers;
            this.rentals = rentals;
            this.vehicleSeq = vehicleSeq;
            this.customerSeq = customerSeq;
            this.rentalSeq = rentalSeq;
        }

        public List<Vehicle> getVehicles() {
            return vehicles;
        }

        public List<Customer> getCustomers() {
            return customers;
        }

        public List<Rental> getRentals() {
            return rentals;
        }

        public int getVehicleSeq() {
            return vehicleSeq;
        }

        public int getCustomerSeq() {
            return customerSeq;
        }

        public int getRentalSeq() {
            return rentalSeq;
        }
    }
}
