package com.airline.dao;

import com.airline.model.Payment;
import com.airline.model.PaymentMethod;
import com.airline.model.PaymentStatus;
import com.airline.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Simulated Payment Transactions.
 */
public class PaymentDAO {

    public boolean createPayment(Payment payment) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return createPayment(conn, payment);
        }
    }

    public boolean createPayment(Connection conn, Payment payment) throws SQLException {
        String sql = "INSERT INTO payments (booking_id, transaction_reference, payment_method, amount, " +
                "payment_status, notes) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, payment.getBookingId());
            stmt.setString(2, payment.getTransactionReference().trim());
            stmt.setString(3, payment.getPaymentMethod().name());
            stmt.setBigDecimal(4, payment.getAmount());
            stmt.setString(5, payment.getPaymentStatus().name());
            stmt.setString(6, payment.getNotes() != null ? payment.getNotes() : "DEMO PAYMENT - NO REAL MONEY CHARGED");

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        payment.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public Payment getPaymentByBookingId(int bookingId) throws SQLException {
        String sql = "SELECT p.*, b.pnr, u.full_name AS customer_name, f.flight_number " +
                "FROM payments p " +
                "JOIN bookings b ON p.booking_id = b.id " +
                "JOIN users u ON b.user_id = u.id " +
                "JOIN flights f ON b.flight_id = f.id " +
                "WHERE p.booking_id = ? " +
                "ORDER BY p.payment_date DESC LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookingId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPayment(rs);
                }
            }
        }
        return null;
    }

    public Payment getPaymentByTransactionReference(String txRef) throws SQLException {
        if (txRef == null || txRef.isBlank()) return null;

        String sql = "SELECT p.*, b.pnr, u.full_name AS customer_name, f.flight_number " +
                "FROM payments p " +
                "JOIN bookings b ON p.booking_id = b.id " +
                "JOIN users u ON b.user_id = u.id " +
                "JOIN flights f ON b.flight_id = f.id " +
                "WHERE p.transaction_reference = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, txRef.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPayment(rs);
                }
            }
        }
        return null;
    }

    public List<Payment> getAllPayments() throws SQLException {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT p.*, b.pnr, u.full_name AS customer_name, f.flight_number " +
                "FROM payments p " +
                "JOIN bookings b ON p.booking_id = b.id " +
                "JOIN users u ON b.user_id = u.id " +
                "JOIN flights f ON b.flight_id = f.id " +
                "ORDER BY p.payment_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToPayment(rs));
            }
        }
        return list;
    }

    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        Payment p = new Payment(
                rs.getInt("id"),
                rs.getInt("booking_id"),
                rs.getString("transaction_reference"),
                PaymentMethod.fromString(rs.getString("payment_method")),
                rs.getBigDecimal("amount"),
                PaymentStatus.fromString(rs.getString("payment_status")),
                rs.getTimestamp("payment_date") != null ? rs.getTimestamp("payment_date").toLocalDateTime() : null,
                rs.getString("notes")
        );
        try {
            p.setPnr(rs.getString("pnr"));
            p.setCustomerName(rs.getString("customer_name"));
            p.setFlightNumber(rs.getString("flight_number"));
        } catch (SQLException ignored) {}
        return p;
    }
}

