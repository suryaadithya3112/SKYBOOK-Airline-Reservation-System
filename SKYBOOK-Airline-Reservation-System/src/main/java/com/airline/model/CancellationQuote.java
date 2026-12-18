package com.airline.model;

import java.math.BigDecimal;

/**
 * Value object representing a preview calculation for cancelling a booking.
 */
public class CancellationQuote {
    private long hoursUntilDeparture;
    private double refundPercentage;
    private BigDecimal originalAmount;
    private BigDecimal cancellationFee;
    private BigDecimal refundAmount;
    private String policyDescription;

    public CancellationQuote(long hoursUntilDeparture, double refundPercentage, BigDecimal originalAmount,
                             BigDecimal cancellationFee, BigDecimal refundAmount, String policyDescription) {
        this.hoursUntilDeparture = hoursUntilDeparture;
        this.refundPercentage = refundPercentage;
        this.originalAmount = originalAmount;
        this.cancellationFee = cancellationFee;
        this.refundAmount = refundAmount;
        this.policyDescription = policyDescription;
    }

    public long getHoursUntilDeparture() {
        return hoursUntilDeparture;
    }

    public double getRefundPercentage() {
        return refundPercentage;
    }

    public BigDecimal getOriginalAmount() {
        return originalAmount;
    }

    public BigDecimal getOriginalFare() {
        return originalAmount;
    }

    public double getPenaltyPercentage() {
        return 100.0 - refundPercentage;
    }

    public BigDecimal getCancellationFee() {
        return cancellationFee;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public String getPolicyDescription() {
        return policyDescription;
    }
}

