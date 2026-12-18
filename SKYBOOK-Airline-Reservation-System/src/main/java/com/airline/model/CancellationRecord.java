package com.airline.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * CancellationRecord entity capturing simulated refund and fee audit details.
 */
public class CancellationRecord {
    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private int id;
    private int bookingId;
    private BigDecimal originalAmount;
    private BigDecimal cancellationFee;
    private BigDecimal refundAmount;
    private String refundStatus;
    private String cancellationReason;
    private LocalDateTime createdAt;

    // Joined presentation fields
    private String pnr;
    private String customerName;
    private String flightNumber;

    public CancellationRecord() {
        this.refundStatus = "SIMULATED_REFUND_PROCESSED";
    }

    public CancellationRecord(int id, int bookingId, BigDecimal originalAmount, BigDecimal cancellationFee,
                              BigDecimal refundAmount, String refundStatus, String cancellationReason,
                              LocalDateTime createdAt) {
        this.id = id;
        this.bookingId = bookingId;
        this.originalAmount = originalAmount;
        this.cancellationFee = cancellationFee;
        this.refundAmount = refundAmount;
        this.refundStatus = refundStatus;
        this.cancellationReason = cancellationReason;
        this.createdAt = createdAt;
    }

    public CancellationRecord(int bookingId, BigDecimal originalAmount, BigDecimal cancellationFee,
                              BigDecimal refundAmount, String cancellationReason) {
        this.bookingId = bookingId;
        this.originalAmount = originalAmount;
        this.cancellationFee = cancellationFee;
        this.refundAmount = refundAmount;
        this.cancellationReason = cancellationReason;
        this.refundStatus = "SIMULATED_REFUND_PROCESSED";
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

    public BigDecimal getOriginalAmount() {
        return originalAmount;
    }

    public void setOriginalAmount(BigDecimal originalAmount) {
        this.originalAmount = originalAmount;
    }

    public BigDecimal getCancellationFee() {
        return cancellationFee;
    }

    public void setCancellationFee(BigDecimal cancellationFee) {
        this.cancellationFee = cancellationFee;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public String getRefundStatus() {
        return refundStatus;
    }

    public void setRefundStatus(String refundStatus) {
        this.refundStatus = refundStatus;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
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

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getFormattedCreatedAt() {
        return createdAt != null ? createdAt.format(DISPLAY_FORMAT) : "";
    }
}

