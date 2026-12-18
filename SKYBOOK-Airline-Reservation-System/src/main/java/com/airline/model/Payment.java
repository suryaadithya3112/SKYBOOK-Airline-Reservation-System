package com.airline.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Payment entity representing a simulated payment transaction.
 */
public class Payment {
    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private int id;
    private int bookingId;
    private String transactionReference;
    private PaymentMethod paymentMethod;
    private BigDecimal amount;
    private PaymentStatus paymentStatus;
    private LocalDateTime paymentDate;
    private String notes;

    // Joined presentation fields
    private String pnr;
    private String customerName;
    private String flightNumber;

    public Payment() {
        this.paymentStatus = PaymentStatus.SUCCESS;
        this.notes = "DEMO PAYMENT - NO REAL MONEY CHARGED";
    }

    public Payment(int id, int bookingId, String transactionReference, PaymentMethod paymentMethod,
                   BigDecimal amount, PaymentStatus paymentStatus, LocalDateTime paymentDate, String notes) {
        this.id = id;
        this.bookingId = bookingId;
        this.transactionReference = transactionReference;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.paymentStatus = paymentStatus;
        this.paymentDate = paymentDate;
        this.notes = notes;
    }

    public Payment(int bookingId, String transactionReference, PaymentMethod paymentMethod,
                   BigDecimal amount, PaymentStatus paymentStatus) {
        this.bookingId = bookingId;
        this.transactionReference = transactionReference;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.paymentStatus = paymentStatus;
        this.notes = "DEMO PAYMENT - NO REAL MONEY CHARGED";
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

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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

    public String getFormattedDate() {
        return paymentDate != null ? paymentDate.format(DISPLAY_FORMAT) : "";
    }
}

