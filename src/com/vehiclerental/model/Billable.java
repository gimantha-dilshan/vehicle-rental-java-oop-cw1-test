package com.vehiclerental.model;

/**
 * Abstraction representing any billable rental item or transaction.
 */
public interface Billable {
    /**
     * Calculates total payable amount for the given number of rental days.
     *
     * @param days number of rental days (must be positive)
     * @return calculated cost in currency units
     */
    double calculateRentalCost(int days);
}
