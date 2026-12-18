package com.airline.dao;

import com.airline.model.CancellationRecord;
import com.airline.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Booking Cancellation records.
 */
public class CancellationDAO {

    public boolean createCancellationRecord(Connection conn, CancellationRecord record) throws SQLException {
        String sql = "INSERT INTO cancellation_records (booking_id, original_amount, cancellation_fee, refund_amount, " +
                "refund_status, cancellation_reason) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, record.getBookingId());
            stmt.setBigDecimal(2, record.getOriginalAmount());
            stmt.setBigDecimal(3, record.getCancellationFee());
            stmt.setBigDecimal(4, record.getRefundAmount());
            stmt.setString(5, record.getRefundStatus() != null ? record.getRefundStatus() : "SIMULATED_REFUND_PROCESSED");
            stmt.setString(6, record.getCancellationReason());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        record.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public CancellationRecord getByBookingId(int bookingId) throws SQLException {
        String sql = "SELECT c.*, b.pnr, u.full_name AS customer_name, f.flight_number " +
                "FROM cancellation_records c " +
                "JOIN bookings b ON c.booking_id = b.id " +
                "JOIN users u ON b.user_id = u.id " +
                "JOIN flights f ON b.flight_id = f.id " +
                "WHERE c.booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookingId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCancellation(rs);
                }
            }
        }
        return null;
    }

    public List<CancellationRecord> getAllCancellations() throws SQLException {
        List<CancellationRecord> list = new ArrayList<>();
        String sql = "SELECT c.*, b.pnr, u.full_name AS customer_name, f.flight_number " +
                "FROM cancellation_records c " +
                "JOIN bookings b ON c.booking_id = b.id " +
                "JOIN users u ON b.user_id = u.id " +
                "JOIN flights f ON b.flight_id = f.id " +
                "ORDER BY c.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToCancellation(rs));
            }
        }
        return list;
    }

    private CancellationRecord mapResultSetToCancellation(ResultSet rs) throws SQLException {
        CancellationRecord rec = new CancellationRecord(
                rs.getInt("id"),
                rs.getInt("booking_id"),
                rs.getBigDecimal("original_amount"),
                rs.getBigDecimal("cancellation_fee"),
                rs.getBigDecimal("refund_amount"),
                rs.getString("refund_status"),
                rs.getString("cancellation_reason"),
                rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null
        );
        try {
            rec.setPnr(rs.getString("pnr"));
            rec.setCustomerName(rs.getString("customer_name"));
            rec.setFlightNumber(rs.getString("flight_number"));
        } catch (SQLException ignored) {}
        return rec;
    }
}

