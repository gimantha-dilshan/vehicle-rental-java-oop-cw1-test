package com.vehiclerental.model;

import com.vehiclerental.exception.ValidationException;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Represents a rental booking linking a {@link Customer}, a {@link Vehicle},
 * rental dates, status lifecycle, and {@link Payment} receipt.
 */
public class Rental implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final double LATE_FEE_MULTIPLIER = 1.5;

    private final String rentalId;
    private final Vehicle vehicle;
    private final Customer customer;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private LocalDate actualReturnDate;
    private final double baseCost;
    private double lateFee;
    private RentalStatus status;
    private final Payment payment;

    public Rental(String rentalId, Vehicle vehicle, Customer customer,
                  LocalDate startDate, LocalDate endDate,
                  String paymentId, PaymentMethod paymentMethod) throws ValidationException {
        if (rentalId == null || rentalId.trim().isEmpty()) {
            throw new ValidationException("Rental ID cannot be blank.");
        }
        if (vehicle == null) {
            throw new ValidationException("Vehicle must be selected.");
        }
        if (customer == null) {
            throw new ValidationException("Customer must be selected.");
        }
        if (startDate == null || endDate == null) {
            throw new ValidationException("Start and end dates are required.");
        }
        if (endDate.isBefore(startDate)) {
            throw new ValidationException("End date cannot be before start date.");
        }

        this.rentalId = rentalId.trim();
        this.vehicle = vehicle;
        this.customer = customer;
        this.startDate = startDate;
        this.endDate = endDate;
        int days = getPlannedDays();
        // Polymorphic call resolved dynamically to Car / Van / Motorbike
        this.baseCost = vehicle.calculateRentalCost(days);
        this.lateFee = 0.0;
        this.status = RentalStatus.ACTIVE;
        this.payment = new Payment(paymentId, this.baseCost, paymentMethod);
    }

    /**
     * Inclusive rental duration (same-day return counts as 1 day).
     */
    public int getPlannedDays() {
        return (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    /**
     * Completes the rental on the given return date and computes any overdue charges.
     */
    public void markReturned(LocalDate returnDate) throws ValidationException {
        if (status != RentalStatus.ACTIVE) {
            throw new ValidationException("Only active rentals can be returned.");
        }
        if (returnDate == null || returnDate.isBefore(startDate)) {
            throw new ValidationException("Return date cannot be before the rental start date.");
        }
        this.actualReturnDate = returnDate;
        long overdueDays = ChronoUnit.DAYS.between(endDate, returnDate);
        if (overdueDays > 0) {
            this.lateFee = Math.round(overdueDays * vehicle.getDailyRate() * LATE_FEE_MULTIPLIER * 100.0) / 100.0;
        } else {
            this.lateFee = 0.0;
        }
        this.payment.setLateFeeAmount(this.lateFee);
        this.status = RentalStatus.RETURNED;
    }

    public void markCancelled() throws ValidationException {
        if (status != RentalStatus.ACTIVE) {
            throw new ValidationException("Only active rentals can be cancelled.");
        }
        this.status = RentalStatus.CANCELLED;
    }

    public String getRentalId() {
        return rentalId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Customer getCustomer() {
        return customer;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public LocalDate getActualReturnDate() {
        return actualReturnDate;
    }

    public double getBaseCost() {
        return baseCost;
    }

    public double getLateFee() {
        return lateFee;
    }

    public double getTotalCost() {
        if (status == RentalStatus.CANCELLED) {
            return 0.0;
        }
        return Math.round((baseCost + lateFee) * 100.0) / 100.0;
    }

    public RentalStatus getStatus() {
        return status;
    }

    public Payment getPayment() {
        return payment;
    }

    public String generateReceiptText() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("       VEHICLE RENTAL RECEIPT\n");
        sb.append("========================================\n");
        sb.append(String.format("Rental ID     : %s%n", rentalId));
        sb.append(String.format("Status        : %s%n", status));
        sb.append(String.format("Customer      : %s (%s)%n", customer.getFullName(), customer.getCustomerId()));
        sb.append(String.format("License No    : %s%n", customer.getDriverLicenseNumber()));
        sb.append("----------------------------------------\n");
        sb.append(String.format("Vehicle       : %s (%s)%n", vehicle.getDisplayName(), vehicle.getVehicleType()));
        sb.append(String.format("Specs         : %s%n", vehicle.getTypeSpecificDetails()));
        sb.append(String.format("Rental Period : %s to %s (%d day(s))%n", startDate, endDate, getPlannedDays()));
        if (actualReturnDate != null) {
            sb.append(String.format("Returned On   : %s%n", actualReturnDate));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("Base Cost     : $%.2f%n", baseCost));
        sb.append(String.format("Late Fee      : $%.2f%n", lateFee));
        sb.append(String.format("Total Payable : $%.2f%n", getTotalCost()));
        sb.append(String.format("Payment       : %s (%s)%n", payment.getPaymentMethod(), payment.getPaymentId()));
        sb.append(String.format("Issued At     : %s%n", payment.getFormattedTimestamp()));
        sb.append("========================================\n");
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Rental other)) return false;
        return Objects.equals(rentalId, other.rentalId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rentalId);
    }
}
