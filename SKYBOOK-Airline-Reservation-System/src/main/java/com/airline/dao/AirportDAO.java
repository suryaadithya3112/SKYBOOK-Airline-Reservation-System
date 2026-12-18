package com.airline.dao;

import com.airline.model.Airport;
import com.airline.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Airport catalog management.
 */
public class AirportDAO {

    public List<Airport> getAllAirports() throws SQLException {
        List<Airport> airports = new ArrayList<>();
        String sql = "SELECT id, airport_code, airport_name, city, country, terminal_information, created_at " +
                "FROM airports ORDER BY airport_code ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                airports.add(mapResultSetToAirport(rs));
            }
        }
        return airports;
    }

    public Airport getById(int id) throws SQLException {
        String sql = "SELECT id, airport_code, airport_name, city, country, terminal_information, created_at " +
                "FROM airports WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAirport(rs);
                }
            }
        }
        return null;
    }

    public Airport getByCode(String airportCode) throws SQLException {
        if (airportCode == null || airportCode.isBlank()) return null;

        String sql = "SELECT id, airport_code, airport_name, city, country, terminal_information, created_at " +
                "FROM airports WHERE UPPER(airport_code) = UPPER(?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, airportCode.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAirport(rs);
                }
            }
        }
        return null;
    }

    public List<Airport> searchAirports(String query) throws SQLException {
        List<Airport> airports = new ArrayList<>();
        if (query == null || query.isBlank()) {
            return getAllAirports();
        }

        String sql = "SELECT id, airport_code, airport_name, city, country, terminal_information, created_at " +
                "FROM airports WHERE UPPER(airport_code) LIKE UPPER(?) " +
                "OR LOWER(city) LIKE LOWER(?) OR LOWER(airport_name) LIKE LOWER(?) " +
                "ORDER BY airport_code ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String term = "%" + query.trim() + "%";
            stmt.setString(1, term);
            stmt.setString(2, term);
            stmt.setString(3, term);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    airports.add(mapResultSetToAirport(rs));
                }
            }
        }
        return airports;
    }

    public boolean createAirport(Airport airport) throws SQLException {
        String sql = "INSERT INTO airports (airport_code, airport_name, city, country, terminal_information) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, airport.getAirportCode());
            stmt.setString(2, airport.getAirportName().trim());
            stmt.setString(3, airport.getCity().trim());
            stmt.setString(4, airport.getCountry().trim());
            stmt.setString(5, airport.getTerminalInformation());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        airport.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean updateAirport(Airport airport) throws SQLException {
        String sql = "UPDATE airports SET airport_code = ?, airport_name = ?, city = ?, country = ?, " +
                "terminal_information = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, airport.getAirportCode());
            stmt.setString(2, airport.getAirportName().trim());
            stmt.setString(3, airport.getCity().trim());
            stmt.setString(4, airport.getCountry().trim());
            stmt.setString(5, airport.getTerminalInformation());
            stmt.setInt(6, airport.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteAirport(int id) throws SQLException {
        String sql = "DELETE FROM airports WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private Airport mapResultSetToAirport(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String code = rs.getString("airport_code");
        String name = rs.getString("airport_name");
        String city = rs.getString("city");
        String country = rs.getString("country");
        String terminal = rs.getString("terminal_information");

        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : null;

        return new Airport(id, code, name, city, country, terminal, createdAt);
    }
}

