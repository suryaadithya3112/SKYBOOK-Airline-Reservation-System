package com.airline.service;

import com.airline.model.CancellationQuote;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Configurable Cancellation Policy Engine.
 * Implements tiered refund rules based on time delta before scheduled departure.
 */
public class CancellationPolicy {

    private double tier1RefundRate = 0.90; // > 48h (90% refund, 10% fee)
    private double tier2RefundRate = 0.75; // 24h - 48h (75% refund, 25% fee)
    private double tier3RefundRate = 0.50; // 6h - 24h (50% refund, 50% fee)
    private double tier4RefundRate = 0.00; // < 6h (0% refund, 100% fee)

    public CancellationPolicy() {
    }

    public CancellationPolicy(double tier1RefundRate, double tier2RefundRate, double tier3RefundRate, double tier4RefundRate) {
        this.tier1RefundRate = tier1RefundRate;
        this.tier2RefundRate = tier2RefundRate;
        this.tier3RefundRate = tier3RefundRate;
        this.tier4RefundRate = tier4RefundRate;
    }

    /**
     * Calculates the cancellation quote given original booking amount and departure time.
     *
     * @param originalAmount Total amount originally paid for the reservation
     * @param departureTime  Scheduled departure timestamp of the flight
     * @param currentTime    Reference time (usually LocalDateTime.now())
     * @return Calculated CancellationQuote
     */
    public CancellationQuote calculateQuote(BigDecimal originalAmount, LocalDateTime departureTime, LocalDateTime currentTime) {
        if (originalAmount == null || originalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            originalAmount = BigDecimal.ZERO;
        }

        long hoursUntilDeparture = 0;
        if (departureTime != null && currentTime != null && departureTime.isAfter(currentTime)) {
            hoursUntilDeparture = Duration.between(currentTime, departureTime).toHours();
        }

        double refundRate;
        String policyDescription;

        if (hoursUntilDeparture > 48) {
            refundRate = tier1RefundRate;
            policyDescription = "> 48 Hours before departure: " + ((int)(refundRate * 100)) + "% simulated refund";
        } else if (hoursUntilDeparture >= 24) {
            refundRate = tier2RefundRate;
            policyDescription = "24–48 Hours before departure: " + ((int)(refundRate * 100)) + "% simulated refund";
        } else if (hoursUntilDeparture >= 6) {
            refundRate = tier3RefundRate;
            policyDescription = "6–24 Hours before departure: " + ((int)(refundRate * 100)) + "% simulated refund";
        } else {
            refundRate = tier4RefundRate;
            policyDescription = "< 6 Hours before departure: Non-refundable (0% refund)";
        }

        BigDecimal refundAmount = originalAmount.multiply(BigDecimal.valueOf(refundRate))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal cancellationFee = originalAmount.subtract(refundAmount)
                .setScale(2, RoundingMode.HALF_UP);

        return new CancellationQuote(hoursUntilDeparture, refundRate, originalAmount, cancellationFee, refundAmount, policyDescription);
    }

    public double getTier1RefundRate() {
        return tier1RefundRate;
    }

    public void setTier1RefundRate(double tier1RefundRate) {
        this.tier1RefundRate = tier1RefundRate;
    }

    public double getTier2RefundRate() {
        return tier2RefundRate;
    }

    public void setTier2RefundRate(double tier2RefundRate) {
        this.tier2RefundRate = tier2RefundRate;
    }

    public double getTier3RefundRate() {
        return tier3RefundRate;
    }

    public void setTier3RefundRate(double tier3RefundRate) {
        this.tier3RefundRate = tier3RefundRate;
    }

    public double getTier4RefundRate() {
        return tier4RefundRate;
    }

    public void setTier4RefundRate(double tier4RefundRate) {
        this.tier4RefundRate = tier4RefundRate;
    }
}

