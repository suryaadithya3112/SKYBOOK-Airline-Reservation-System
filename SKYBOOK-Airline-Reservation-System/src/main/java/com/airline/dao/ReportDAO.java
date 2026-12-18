package com.airline.dao;

import com.airline.model.RevenueReport;
import com.airline.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for revenue analytics and operational reporting.
 */
public class ReportDAO {

    /**
     * Generates a complete revenue and reservations report.
     */
    public RevenueReport getRevenueReport() throws SQLException {
        RevenueReport report = new RevenueReport();

        String summarySql = "SELECT " +
                "COALESCE(SUM(CASE WHEN status = 'CONFIRMED' THEN total_amount ELSE 0 END), 0) AS total_revenue, " +
                "COUNT(*) AS total_bookings, " +
                "COALESCE(SUM(CASE WHEN status = 'CONFIRMED' THEN 1 ELSE 0 END), 0) AS confirmed_bookings, " +
                "COALESCE(SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END), 0) AS cancelled_bookings, " +
                "COALESCE(SUM(CASE WHEN status = 'CONFIRMED' THEN total_passengers ELSE 0 END), 0) AS total_passengers " +
                "FROM bookings";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(summarySql)) {

            if (rs.next()) {
                report.setTotalRevenue(rs.getBigDecimal("total_revenue"));
                report.setTotalBookings(rs.getInt("total_bookings"));
                report.setConfirmedBookings(rs.getInt("confirmed_bookings"));
                report.setCancelledBookings(rs.getInt("cancelled_bookings"));
                report.setTotalPassengers(rs.getInt("total_passengers"));
            }
        }

        // Flight-wise revenue breakdown
        String breakdownSql = "SELECT f.flight_number, f.airline, f.source, f.destination, " +
                "COUNT(b.id) AS bookings_count, " +
                "COALESCE(SUM(CASE WHEN b.status = 'CONFIRMED' THEN b.total_passengers ELSE 0 END), 0) AS passengers_count, " +
                "COALESCE(SUM(CASE WHEN b.status = 'CONFIRMED' THEN b.total_amount ELSE 0 END), 0) AS flight_revenue " +
                "FROM flights f " +
                "LEFT JOIN bookings b ON f.id = b.flight_id " +
                "GROUP BY f.id, f.flight_number, f.airline, f.source, f.destination " +
                "ORDER BY flight_revenue DESC";

        List<RevenueReport.FlightRevenueItem> items = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(breakdownSql)) {

            while (rs.next()) {
                String flightNo = rs.getString("flight_number");
                String airline = rs.getString("airline");
                String route = rs.getString("source") + " -> " + rs.getString("destination");
                int bookingsCount = rs.getInt("bookings_count");
                int passengersCount = rs.getInt("passengers_count");
                BigDecimal revenue = rs.getBigDecimal("flight_revenue");

                items.add(new RevenueReport.FlightRevenueItem(flightNo, airline, route, bookingsCount, passengersCount, revenue));
            }
        }
        report.setFlightBreakdown(items);

        return report;
    }
}
