package com.airline.model;

import java.math.BigDecimal;

/**
 * Value object representing a preview calculation for rescheduling a flight.
 */
public class ReschedulingQuote {
    private BigDecimal oldTotalFare;
    private BigDecimal newTotalFare;
    private BigDecimal fareDifference; // Positive = more to pay, Negative = simulated refund, Zero = even
    private int passengersCount;
    private String oldFlightNumber;
    private String newFlightNumber;

    public ReschedulingQuote(BigDecimal oldTotalFare, BigDecimal newTotalFare, BigDecimal fareDifference,
                             int passengersCount, String oldFlightNumber, String newFlightNumber) {
        this.oldTotalFare = oldTotalFare;
        this.newTotalFare = newTotalFare;
        this.fareDifference = fareDifference;
        this.passengersCount = passengersCount;
        this.oldFlightNumber = oldFlightNumber;
        this.newFlightNumber = newFlightNumber;
    }

    public BigDecimal getOldTotalFare() {
        return oldTotalFare;
    }

    public BigDecimal getNewTotalFare() {
        return newTotalFare;
    }

    public BigDecimal getFareDifference() {
        return fareDifference;
    }

    public int getPassengersCount() {
        return passengersCount;
    }

    public String getOldFlightNumber() {
        return oldFlightNumber;
    }

    public String getNewFlightNumber() {
        return newFlightNumber;
    }

    public boolean isAdditionalPaymentRequired() {
        return fareDifference.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isRefundDue() {
        return fareDifference.compareTo(BigDecimal.ZERO) < 0;
    }
}

