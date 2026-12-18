package com.airline.service;

import com.airline.dao.PaymentDAO;
import com.airline.model.Payment;
import com.airline.model.PaymentMethod;
import com.airline.model.PaymentStatus;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.List;

/**
 * Service managing simulated payment transactions with zero real money processing.
 */
public class PaymentService {

    public static final String DEMO_PAYMENT_DISCLAIMER = "DEMO PAYMENT – NO REAL MONEY WILL BE CHARGED";

    private final PaymentDAO paymentDAO;
    private final SecureRandom random = new SecureRandom();
    private boolean forceFailureForTesting = false;

    public PaymentService() {
        this.paymentDAO = new PaymentDAO();
    }

    public PaymentService(PaymentDAO paymentDAO) {
        this.paymentDAO = paymentDAO;
    }

    /**
     * Internal testing configuration to simulate bank decline without exposing controls to customers.
     */
    public void setForceFailureForTesting(boolean forceFailureForTesting) {
        this.forceFailureForTesting = forceFailureForTesting;
    }

    public boolean isForceFailureForTesting() {
        return forceFailureForTesting;
    }

    /**
     * Generates a unique simulated transaction reference (e.g. TXN-PAY-948271).
     */
    public String generateTransactionReference() {
        int code = 100000 + random.nextInt(900000);
        return "TXN-PAY-" + code;
    }

    /**
     * Processes a simulated payment for a flight reservation using internal failure flag state.
     */
    public Payment processPayment(int bookingId, PaymentMethod method, BigDecimal amount)
            throws SQLException, IllegalArgumentException, IllegalStateException {
        return processPayment(bookingId, method, amount, this.forceFailureForTesting);
    }

    /**
     * Processes a simulated payment for a flight reservation.
     *
     * @param bookingId       ID of the reservation
     * @param method          Selected payment method (UPI, Card, Net Banking, Wallet)
     * @param amount          Payable amount
     * @param simulateFailure If true, generates a simulated failure for testing/demo
     * @return Payment transaction record
     */
    public Payment processPayment(int bookingId, PaymentMethod method, BigDecimal amount, boolean simulateFailure)
            throws SQLException, IllegalArgumentException, IllegalStateException {

        if (bookingId <= 0) {
            throw new IllegalArgumentException("Valid booking ID is required for payment.");
        }
        if (method == null) {
            throw new IllegalArgumentException("Please select a payment method.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Payment amount cannot be negative.");
        }

        String txRef = generateTransactionReference();
        PaymentStatus status = simulateFailure ? PaymentStatus.FAILED : PaymentStatus.SUCCESS;
        String notes = simulateFailure
                ? "SIMULATED DECLINE - User requested failure test"
                : DEMO_PAYMENT_DISCLAIMER;

        Payment payment = new Payment(bookingId, txRef, method, amount, status);
        payment.setNotes(notes);

        boolean recorded = paymentDAO.createPayment(payment);
        if (!recorded) {
            throw new SQLException("Failed to record simulated payment transaction.");
        }

        if (simulateFailure) {
            throw new IllegalStateException("Payment Simulated Failure: Transaction declined by bank simulator.");
        }

        return payment;
    }

    /**
     * Validates UPI input ID (e.g. rahul@okaxis or user@upi).
     */
    public void validateUPI(String upiId) throws IllegalArgumentException {
        if (upiId == null || upiId.trim().isEmpty()) {
            throw new IllegalArgumentException("UPI ID cannot be blank (e.g., user@okhdfcbank).");
        }
        if (!upiId.contains("@") || upiId.length() < 5) {
            throw new IllegalArgumentException("Invalid UPI ID format. Expected format: name@bank.");
        }
    }

    /**
     * Validates simulated card inputs without storing sensitive cardholder details.
     */
    public void validateCard(String cardHolder, String cardNumber, String expiry, String cvv) throws IllegalArgumentException {
        if (cardHolder == null || cardHolder.trim().isEmpty()) {
            throw new IllegalArgumentException("Cardholder name is required.");
        }
        if (cardNumber == null || cardNumber.replaceAll("\\s+", "").length() < 13) {
            throw new IllegalArgumentException("Card number must be 13 to 19 digits.");
        }
        if (expiry == null || !expiry.matches("^(0[1-9]|1[0-2])/(\\d{2}|\\d{4})$")) {
            throw new IllegalArgumentException("Expiry date must be in MM/YY format (e.g. 12/28).");
        }
        if (cvv == null || !cvv.matches("^\\d{3,4}$")) {
            throw new IllegalArgumentException("CVV must be 3 or 4 digits.");
        }
    }

    /**
     * Validates Net Banking selection.
     */
    public void validateNetBanking(String bankName) throws IllegalArgumentException {
        if (bankName == null || bankName.trim().isEmpty() || bankName.equalsIgnoreCase("Select Bank")) {
            throw new IllegalArgumentException("Please select your bank for Net Banking transfer.");
        }
    }

    /**
     * Validates Mobile Wallet input.
     */
    public void validateWallet(String walletName, String mobile) throws IllegalArgumentException {
        if (walletName == null || walletName.trim().isEmpty() || walletName.equalsIgnoreCase("Select Wallet")) {
            throw new IllegalArgumentException("Please select a mobile wallet provider.");
        }
        if (mobile == null || mobile.trim().length() < 10) {
            throw new IllegalArgumentException("Enter a valid 10-digit registered mobile number.");
        }
    }

    public Payment getPaymentForBooking(int bookingId) throws SQLException {
        return paymentDAO.getPaymentByBookingId(bookingId);
    }

    public List<Payment> getAllPayments() throws SQLException {
        return paymentDAO.getAllPayments();
    }
}

