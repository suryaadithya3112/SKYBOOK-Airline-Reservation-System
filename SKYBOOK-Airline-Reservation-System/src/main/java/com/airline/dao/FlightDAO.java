package com.airline.dao;

import com.airline.model.Flight;
import com.airline.model.FlightFilterCriteria;
import com.airline.model.FlightStatus;
import com.airline.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Flight catalog and management.
 * Upgraded in V2.0 to support Aircraft Models, Airport IATA codes, and Advanced Filtering.
 */
public class FlightDAO {

    /**
     * Advanced flight search with multi-faceted filtering in V2.0.
     */
    public List<Flight> searchFlightsAdvanced(FlightFilterCriteria criteria) throws SQLException {
        if (criteria == null) {
            return getAllScheduledFlightsWithDetails();
        }

        List<Flight> flights = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM flights WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (criteria.getSource() != null && !criteria.getSource().isBlank()) {
            sql.append(" AND (LOWER(source) = LOWER(?) OR UPPER(source_airport_code) = UPPER(?))");
            params.add(criteria.getSource().trim());
            params.add(criteria.getSource().trim());
        }

        if (criteria.getDestination() != null && !criteria.getDestination().isBlank()) {
            sql.append(" AND (LOWER(destination) = LOWER(?) OR UPPER(destination_airport_code) = UPPER(?))");
            params.add(criteria.getDestination().trim());
            params.add(criteria.getDestination().trim());
        }

        if (criteria.getTravelDate() != null) {
            if (criteria.getTravelDate().isBefore(LocalDate.now())) {
                return flights; // Past travel dates cannot have upcoming bookable flights
            }
            sql.append(" AND DATE(departure_time) = ?");
            params.add(java.sql.Date.valueOf(criteria.getTravelDate()));
            if (criteria.getTravelDate().equals(LocalDate.now())) {
                sql.append(" AND departure_time >= ?");
                params.add(Timestamp.valueOf(LocalDateTime.now()));
            }
        } else {
            sql.append(" AND departure_time >= ?");
            params.add(Timestamp.valueOf(LocalDateTime.now()));
        }

        if (criteria.getAirline() != null && !criteria.getAirline().isBlank() && !criteria.getAirline().equalsIgnoreCase("All Airlines")) {
            sql.append(" AND LOWER(airline) = LOWER(?)");
            params.add(criteria.getAirline().trim());
        }

        if (criteria.getManufacturer() != null && !criteria.getManufacturer().isBlank() && !criteria.getManufacturer().equalsIgnoreCase("All Manufacturers")) {
            sql.append(" AND LOWER(aircraft_model) LIKE LOWER(?)");
            params.add("%" + criteria.getManufacturer().trim() + "%");
        }

        if (criteria.getAircraftModel() != null && !criteria.getAircraftModel().isBlank() && !criteria.getAircraftModel().equalsIgnoreCase("All Models")) {
            sql.append(" AND LOWER(aircraft_model) = LOWER(?)");
            params.add(criteria.getAircraftModel().trim());
        }

        if (criteria.getMinPrice() != null) {
            sql.append(" AND price >= ?");
            params.add(criteria.getMinPrice());
        }

        if (criteria.getMaxPrice() != null) {
            sql.append(" AND price <= ?");
            params.add(criteria.getMaxPrice());
        }

        if (criteria.getMinAvailableSeats() != null && criteria.getMinAvailableSeats() > 0) {
            sql.append(" AND available_seats >= ?");
            params.add(criteria.getMinAvailableSeats());
        } else {
            sql.append(" AND available_seats > 0");
        }

        if (criteria.getTimeSlot() != null && !criteria.getTimeSlot().isBlank() && !criteria.getTimeSlot().equalsIgnoreCase("ANY")) {
            switch (criteria.getTimeSlot().toUpperCase()) {
                case "MORNING" -> sql.append(" AND HOUR(departure_time) >= 6 AND HOUR(departure_time) < 12");
                case "AFTERNOON" -> sql.append(" AND HOUR(departure_time) >= 12 AND HOUR(departure_time) < 18");
                case "EVENING" -> sql.append(" AND HOUR(departure_time) >= 18 AND HOUR(departure_time) < 24");
                case "NIGHT" -> sql.append(" AND HOUR(departure_time) >= 0 AND HOUR(departure_time) < 6");
            }
        }

        sql.append(" AND status = 'SCHEDULED' ORDER BY departure_time ASC, flight_number ASC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    flights.add(mapResultSetToFlight(rs));
                }
            }
        }
        return flights;
    }

    /**
     * Dedicated method for the All Scheduled Flights catalog.
     */
    public List<Flight> getAllScheduledFlightsWithDetails() throws SQLException {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT * FROM flights WHERE status = 'SCHEDULED' AND departure_time >= ? ORDER BY departure_time ASC, flight_number ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    flights.add(mapResultSetToFlight(rs));
                }
            }
        }
        return flights;
    }

    public List<String> getDistinctAirlines() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT airline FROM flights ORDER BY airline ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(rs.getString("airline"));
            }
        }
        return list;
    }

    /**
     * Searches scheduled flights matching source, destination, and travel date.
     */
    public List<Flight> searchFlights(String source, String destination, LocalDate travelDate) throws SQLException {
        List<Flight> flights = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT * FROM flights WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (source != null && !source.isBlank()) {
            sql.append(" AND (LOWER(source) = LOWER(?) OR UPPER(source_airport_code) = UPPER(?))");
            params.add(source.trim());
            params.add(source.trim());
        }

        if (destination != null && !destination.isBlank()) {
            sql.append(" AND (LOWER(destination) = LOWER(?) OR UPPER(destination_airport_code) = UPPER(?))");
            params.add(destination.trim());
            params.add(destination.trim());
        }

        if (travelDate != null) {
            sql.append(" AND DATE(departure_time) = ?");
            params.add(java.sql.Date.valueOf(travelDate));
            if (travelDate.equals(LocalDate.now())) {
                sql.append(" AND departure_time >= ?");
                params.add(Timestamp.valueOf(LocalDateTime.now()));
            }
        } else {
            sql.append(" AND departure_time >= ?");
            params.add(Timestamp.valueOf(LocalDateTime.now()));
        }

        sql.append(" AND status = 'SCHEDULED' AND available_seats > 0 ORDER BY departure_time ASC, flight_number ASC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    flights.add(mapResultSetToFlight(rs));
                }
            }
        }
        return flights;
    }

    /**
     * Retrieves all flights for administration and overview, sorted by departure time ascending, then flight number.
     */
    public List<Flight> getAllFlights() throws SQLException {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT * FROM flights ORDER BY departure_time ASC, flight_number ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                flights.add(mapResultSetToFlight(rs));
            }
        }
        return flights;
    }

    /**
     * Retrieves valid alternative flights for rescheduling an existing confirmed booking.
     * Enforces: same route (source & destination / IATA codes), future departure, scheduled status,
     * sufficient available seats, excluding the current flight, sorted by earliest departure.
     */
    public List<Flight> getAlternativeFlightsForReschedule(
            int currentFlightId, String source, String destination,
            String sourceAirportCode, String destAirportCode, int requiredSeats) throws SQLException {

        List<Flight> flights = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT * FROM flights WHERE id != ? AND status = 'SCHEDULED' AND available_seats >= ? AND departure_time > ? "
        );
        List<Object> params = new ArrayList<>();
        params.add(currentFlightId);
        params.add(requiredSeats);
        params.add(Timestamp.valueOf(LocalDateTime.now()));

        sql.append("AND ((LOWER(source) = LOWER(?) AND LOWER(destination) = LOWER(?)) ");
        params.add(source != null ? source.trim() : "");
        params.add(destination != null ? destination.trim() : "");

        if (sourceAirportCode != null && !sourceAirportCode.isBlank() && destAirportCode != null && !destAirportCode.isBlank()) {
            sql.append("OR (source_airport_code IS NOT NULL AND destination_airport_code IS NOT NULL AND UPPER(source_airport_code) = UPPER(?) AND UPPER(destination_airport_code) = UPPER(?)) ");
            params.add(sourceAirportCode.trim());
            params.add(destAirportCode.trim());
        }
        sql.append(") ORDER BY departure_time ASC, flight_number ASC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    flights.add(mapResultSetToFlight(rs));
                }
            }
        }
        return flights;
    }

    public Flight getById(int id) throws SQLException {
        String sql = "SELECT * FROM flights WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToFlight(rs);
                }
            }
        }
        return null;
    }

    public boolean addFlight(Flight flight) throws SQLException {
        // Try upgraded insert first
        String sqlWithV2 = "INSERT INTO flights (flight_number, airline, source, destination, " +
                "source_airport_code, destination_airport_code, aircraft_model, aircraft_model_id, " +
                "departure_time, arrival_time, price, total_seats, available_seats, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlWithV2, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, flight.getFlightNumber().trim());
            stmt.setString(2, flight.getAirline().trim());
            stmt.setString(3, flight.getSource().trim());
            stmt.setString(4, flight.getDestination().trim());
            stmt.setString(5, flight.getSourceAirportCode());
            stmt.setString(6, flight.getDestinationAirportCode());
            stmt.setString(7, flight.getAircraftModel());
            if (flight.getAircraftModelId() != null) {
                stmt.setInt(8, flight.getAircraftModelId());
            } else {
                stmt.setNull(8, java.sql.Types.INTEGER);
            }
            stmt.setTimestamp(9, Timestamp.valueOf(flight.getDepartureTime()));
            stmt.setTimestamp(10, Timestamp.valueOf(flight.getArrivalTime()));
            stmt.setBigDecimal(11, flight.getPrice());
            stmt.setInt(12, flight.getTotalSeats());
            stmt.setInt(13, flight.getAvailableSeats() > 0 ? flight.getAvailableSeats() : flight.getTotalSeats());
            stmt.setString(14, flight.getStatus() != null ? flight.getStatus().name() : FlightStatus.SCHEDULED.name());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        flight.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException ex) {
            // Fallback for base schema without V2 columns (e.g. initial H2 tests)
            return addFlightLegacy(flight);
        }
        return false;
    }

    private boolean addFlightLegacy(Flight flight) throws SQLException {
        String legacySql = "INSERT INTO flights (flight_number, airline, source, destination, departure_time, arrival_time, " +
                "price, total_seats, available_seats, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(legacySql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, flight.getFlightNumber().trim());
            stmt.setString(2, flight.getAirline().trim());
            stmt.setString(3, flight.getSource().trim());
            stmt.setString(4, flight.getDestination().trim());
            stmt.setTimestamp(5, Timestamp.valueOf(flight.getDepartureTime()));
            stmt.setTimestamp(6, Timestamp.valueOf(flight.getArrivalTime()));
            stmt.setBigDecimal(7, flight.getPrice());
            stmt.setInt(8, flight.getTotalSeats());
            stmt.setInt(9, flight.getAvailableSeats() > 0 ? flight.getAvailableSeats() : flight.getTotalSeats());
            stmt.setString(10, flight.getStatus() != null ? flight.getStatus().name() : FlightStatus.SCHEDULED.name());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        flight.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean updateFlight(Flight flight) throws SQLException {
        String sqlWithV2 = "UPDATE flights SET flight_number = ?, airline = ?, source = ?, destination = ?, " +
                "source_airport_code = ?, destination_airport_code = ?, aircraft_model = ?, aircraft_model_id = ?, " +
                "departure_time = ?, arrival_time = ?, price = ?, total_seats = ?, available_seats = ?, status = ? " +
                "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlWithV2)) {

            stmt.setString(1, flight.getFlightNumber().trim());
            stmt.setString(2, flight.getAirline().trim());
            stmt.setString(3, flight.getSource().trim());
            stmt.setString(4, flight.getDestination().trim());
            stmt.setString(5, flight.getSourceAirportCode());
            stmt.setString(6, flight.getDestinationAirportCode());
            stmt.setString(7, flight.getAircraftModel());
            if (flight.getAircraftModelId() != null) {
                stmt.setInt(8, flight.getAircraftModelId());
            } else {
                stmt.setNull(8, java.sql.Types.INTEGER);
            }
            stmt.setTimestamp(9, Timestamp.valueOf(flight.getDepartureTime()));
            stmt.setTimestamp(10, Timestamp.valueOf(flight.getArrivalTime()));
            stmt.setBigDecimal(11, flight.getPrice());
            stmt.setInt(12, flight.getTotalSeats());
            stmt.setInt(13, flight.getAvailableSeats());
            stmt.setString(14, flight.getStatus().name());
            stmt.setInt(15, flight.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            return updateFlightLegacy(flight);
        }
    }

    private boolean updateFlightLegacy(Flight flight) throws SQLException {
        String legacySql = "UPDATE flights SET flight_number = ?, airline = ?, source = ?, destination = ?, " +
                "departure_time = ?, arrival_time = ?, price = ?, total_seats = ?, available_seats = ?, status = ? " +
                "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(legacySql)) {

            stmt.setString(1, flight.getFlightNumber().trim());
            stmt.setString(2, flight.getAirline().trim());
            stmt.setString(3, flight.getSource().trim());
            stmt.setString(4, flight.getDestination().trim());
            stmt.setTimestamp(5, Timestamp.valueOf(flight.getDepartureTime()));
            stmt.setTimestamp(6, Timestamp.valueOf(flight.getArrivalTime()));
            stmt.setBigDecimal(7, flight.getPrice());
            stmt.setInt(8, flight.getTotalSeats());
            stmt.setInt(9, flight.getAvailableSeats());
            stmt.setString(10, flight.getStatus().name());
            stmt.setInt(11, flight.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteFlight(int flightId) throws SQLException {
        String sql = "DELETE FROM flights WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, flightId);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<String> getDistinctSources() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT source FROM flights ORDER BY source ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(rs.getString("source"));
            }
        }
        return list;
    }

    public List<String> getDistinctDestinations() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT destination FROM flights ORDER BY destination ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(rs.getString("destination"));
            }
        }
        return list;
    }

    private Flight mapResultSetToFlight(ResultSet rs) throws SQLException {
        Timestamp depTs = rs.getTimestamp("departure_time");
        Timestamp arrTs = rs.getTimestamp("arrival_time");
        Timestamp createdTs = null;
        try {
            createdTs = rs.getTimestamp("created_at");
        } catch (SQLException ignored) {}

        Flight flight = new Flight(
                rs.getInt("id"),
                rs.getString("flight_number"),
                rs.getString("airline"),
                rs.getString("source"),
                rs.getString("destination"),
                depTs != null ? depTs.toLocalDateTime() : null,
                arrTs != null ? arrTs.toLocalDateTime() : null,
                rs.getBigDecimal("price"),
                rs.getInt("total_seats"),
                rs.getInt("available_seats"),
                FlightStatus.fromString(rs.getString("status")),
                createdTs != null ? createdTs.toLocalDateTime() : null
        );

        try {
            flight.setAircraftModel(rs.getString("aircraft_model"));
        } catch (SQLException ignored) {}

        try {
            int modelId = rs.getInt("aircraft_model_id");
            if (!rs.wasNull()) {
                flight.setAircraftModelId(modelId);
            }
        } catch (SQLException ignored) {}

        try {
            flight.setSourceAirportCode(rs.getString("source_airport_code"));
        } catch (SQLException ignored) {}

        try {
            flight.setDestinationAirportCode(rs.getString("destination_airport_code"));
        } catch (SQLException ignored) {}

        return flight;
    }
}
