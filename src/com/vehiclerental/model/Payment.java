package com.vehiclerental.model;

import com.vehiclerental.exception.ValidationException;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Records payment information associated with a rental transaction.
 */
public class Payment implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String paymentId;
    private final double baseAmount;
    private double lateFeeAmount;
    private final PaymentMethod paymentMethod;
    private final LocalDateTime createdAt;

    public Payment(String paymentId, double baseAmount, PaymentMethod paymentMethod) throws ValidationException {
        if (paymentId == null || paymentId.trim().isEmpty()) {
            throw new ValidationException("Payment ID cannot be blank.");
        }
        if (baseAmount < 0) {
            throw new ValidationException("Payment amount cannot be negative.");
        }
        if (paymentMethod == null) {
            throw new ValidationException("Payment method cannot be null.");
        }
        this.paymentId = paymentId.trim();
        this.baseAmount = baseAmount;
        this.lateFeeAmount = 0.0;
        this.paymentMethod = paymentMethod;
        this.createdAt = LocalDateTime.now();
    }

    public String getPaymentId() {
        return paymentId;
    }

    public double getBaseAmount() {
        return baseAmount;
    }

    public double getLateFeeAmount() {
        return lateFeeAmount;
    }

    public void setLateFeeAmount(double lateFeeAmount) throws ValidationException {
        if (lateFeeAmount < 0) {
            throw new ValidationException("Late fee cannot be negative.");
        }
        this.lateFeeAmount = Math.round(lateFeeAmount * 100.0) / 100.0;
    }

    public double getTotalPaid() {
        return Math.round((baseAmount + lateFeeAmount) * 100.0) / 100.0;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getFormattedTimestamp() {
        return createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}
