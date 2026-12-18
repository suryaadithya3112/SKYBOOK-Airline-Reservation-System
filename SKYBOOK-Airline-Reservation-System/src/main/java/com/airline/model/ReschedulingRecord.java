package com.airline.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ReschedulingRecord entity capturing full audit history of flight rescheduling.
 */
public class ReschedulingRecord {
    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private int id;
    private int bookingId;
    private int oldFlightId;
    private int newFlightId;
    private BigDecimal oldAmount;
    private BigDecimal newAmount;
    private BigDecimal fareDifference;
    private LocalDateTime reschedulingDate;
    private String status;

    // Joined presentation fields
    private String pnr;
    private String customerName;
    private String oldFlightNumber;
    private String newFlightNumber;
    private String oldRoute;
    private String newRoute;
    private LocalDate newTravelDate;

    public ReschedulingRecord() {
        this.status = "COMPLETED";
    }

    public ReschedulingRecord(int id, int bookingId, int oldFlightId, int newFlightId, BigDecimal oldAmount,
                              BigDecimal newAmount, BigDecimal fareDifference, LocalDateTime reschedulingDate,
                              String status) {
        this.id = id;
        this.bookingId = bookingId;
        this.oldFlightId = oldFlightId;
        this.newFlightId = newFlightId;
        this.oldAmount = oldAmount;
        this.newAmount = newAmount;
        this.fareDifference = fareDifference;
        this.reschedulingDate = reschedulingDate;
        this.status = status;
    }

    public ReschedulingRecord(int bookingId, int oldFlightId, int newFlightId, BigDecimal oldAmount,
                              BigDecimal newAmount, BigDecimal fareDifference) {
        this.bookingId = bookingId;
        this.oldFlightId = oldFlightId;
        this.newFlightId = newFlightId;
        this.oldAmount = oldAmount;
        this.newAmount = newAmount;
        this.fareDifference = fareDifference;
        this.status = "COMPLETED";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getOldFlightId() {
        return oldFlightId;
    }

    public void setOldFlightId(int oldFlightId) {
        this.oldFlightId = oldFlightId;
    }

    public int getNewFlightId() {
        return newFlightId;
    }

    public void setNewFlightId(int newFlightId) {
        this.newFlightId = newFlightId;
    }

    public BigDecimal getOldAmount() {
        return oldAmount;
    }

    public void setOldAmount(BigDecimal oldAmount) {
        this.oldAmount = oldAmount;
    }

    public BigDecimal getNewAmount() {
        return newAmount;
    }

    public void setNewAmount(BigDecimal newAmount) {
        this.newAmount = newAmount;
    }

    public BigDecimal getFareDifference() {
        return fareDifference;
    }

    public void setFareDifference(BigDecimal fareDifference) {
        this.fareDifference = fareDifference;
    }

    public LocalDateTime getReschedulingDate() {
        return reschedulingDate;
    }

    public void setReschedulingDate(LocalDateTime reschedulingDate) {
        this.reschedulingDate = reschedulingDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getOldFlightNumber() {
        return oldFlightNumber;
    }

    public void setOldFlightNumber(String oldFlightNumber) {
        this.oldFlightNumber = oldFlightNumber;
    }

    public String getNewFlightNumber() {
        return newFlightNumber;
    }

    public void setNewFlightNumber(String newFlightNumber) {
        this.newFlightNumber = newFlightNumber;
    }

    public String getOldRoute() {
        return oldRoute;
    }

    public void setOldRoute(String oldRoute) {
        this.oldRoute = oldRoute;
    }

    public String getNewRoute() {
        return newRoute;
    }

    public void setNewRoute(String newRoute) {
        this.newRoute = newRoute;
    }

    public LocalDate getNewTravelDate() {
        return newTravelDate;
    }

    public void setNewTravelDate(LocalDate newTravelDate) {
        this.newTravelDate = newTravelDate;
    }

    public String getFormattedDate() {
        return reschedulingDate != null ? reschedulingDate.format(DISPLAY_FORMAT) : "";
    }

    public boolean isPaymentRequired() {
        return fareDifference != null && fareDifference.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isRefundDue() {
        return fareDifference != null && fareDifference.compareTo(BigDecimal.ZERO) < 0;
    }
}

