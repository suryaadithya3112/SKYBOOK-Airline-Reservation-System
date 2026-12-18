package com.airline.dao;

import com.airline.model.ReschedulingRecord;
import com.airline.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Flight Rescheduling history audit ledger.
 */
public class ReschedulingDAO {

    public boolean createReschedulingRecord(Connection conn, ReschedulingRecord record) throws SQLException {
        String sql = "INSERT INTO rescheduling_history (booking_id, old_flight_id, new_flight_id, old_amount, " +
                "new_amount, fare_difference, status) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, record.getBookingId());
            stmt.setInt(2, record.getOldFlightId());
            stmt.setInt(3, record.getNewFlightId());
            stmt.setBigDecimal(4, record.getOldAmount());
            stmt.setBigDecimal(5, record.getNewAmount());
            stmt.setBigDecimal(6, record.getFareDifference());
            stmt.setString(7, record.getStatus() != null ? record.getStatus() : "COMPLETED");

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

    public List<ReschedulingRecord> getHistoryByBookingId(int bookingId) throws SQLException {
        List<ReschedulingRecord> list = new ArrayList<>();
        String sql = "SELECT r.*, b.pnr, b.travel_date, u.full_name AS customer_name, " +
                "f_old.flight_number AS old_flight_no, CONCAT(f_old.source, ' -> ', f_old.destination) AS old_route, " +
                "f_new.flight_number AS new_flight_no, CONCAT(f_new.source, ' -> ', f_new.destination) AS new_route " +
                "FROM rescheduling_history r " +
                "JOIN bookings b ON r.booking_id = b.id " +
                "JOIN users u ON b.user_id = u.id " +
                "JOIN flights f_old ON r.old_flight_id = f_old.id " +
                "JOIN flights f_new ON r.new_flight_id = f_new.id " +
                "WHERE r.booking_id = ? " +
                "ORDER BY r.rescheduling_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookingId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToRescheduling(rs));
                }
            }
        }
        return list;
    }

    public List<ReschedulingRecord> getAllReschedulingHistory() throws SQLException {
        List<ReschedulingRecord> list = new ArrayList<>();
        String sql = "SELECT r.*, b.pnr, b.travel_date, u.full_name AS customer_name, " +
                "f_old.flight_number AS old_flight_no, CONCAT(f_old.source, ' -> ', f_old.destination) AS old_route, " +
                "f_new.flight_number AS new_flight_no, CONCAT(f_new.source, ' -> ', f_new.destination) AS new_route " +
                "FROM rescheduling_history r " +
                "JOIN bookings b ON r.booking_id = b.id " +
                "JOIN users u ON b.user_id = u.id " +
                "JOIN flights f_old ON r.old_flight_id = f_old.id " +
                "JOIN flights f_new ON r.new_flight_id = f_new.id " +
                "ORDER BY r.rescheduling_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToRescheduling(rs));
            }
        }
        return list;
    }

    private ReschedulingRecord mapResultSetToRescheduling(ResultSet rs) throws SQLException {
        ReschedulingRecord rec = new ReschedulingRecord(
                rs.getInt("id"),
                rs.getInt("booking_id"),
                rs.getInt("old_flight_id"),
                rs.getInt("new_flight_id"),
                rs.getBigDecimal("old_amount"),
                rs.getBigDecimal("new_amount"),
                rs.getBigDecimal("fare_difference"),
                rs.getTimestamp("rescheduling_date") != null ? rs.getTimestamp("rescheduling_date").toLocalDateTime() : null,
                rs.getString("status")
        );
        try {
            rec.setPnr(rs.getString("pnr"));
            rec.setCustomerName(rs.getString("customer_name"));
            rec.setOldFlightNumber(rs.getString("old_flight_no"));
            rec.setNewFlightNumber(rs.getString("new_flight_no"));
            rec.setOldRoute(rs.getString("old_route"));
            rec.setNewRoute(rs.getString("new_route"));
            Date td = rs.getDate("travel_date");
            if (td != null) {
                rec.setNewTravelDate(td.toLocalDate());
            }
        } catch (SQLException ignored) {}
        return rec;
    }
}

