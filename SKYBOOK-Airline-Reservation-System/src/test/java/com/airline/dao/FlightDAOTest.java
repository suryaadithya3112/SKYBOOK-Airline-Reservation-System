package com.airline.dao;

import com.airline.model.Flight;
import com.airline.model.FlightFilterCriteria;
import com.airline.util.DBConnection;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FlightDAOTest {

    private static JdbcDataSource dataSource;
    private FlightDAO flightDAO;

    @BeforeAll
    static void setupDatabase() throws SQLException {
        dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:flight_filter_test_db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        dataSource.setUser("sa");
        dataSource.setPassword("");

        DBConnection.setCustomConnectionSupplier(() -> {
            try {
                return dataSource.getConnection();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });

        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS flights (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "flight_number VARCHAR(20) NOT NULL UNIQUE, " +
                    "airline VARCHAR(50) NOT NULL, " +
                    "source VARCHAR(50) NOT NULL, " +
                    "destination VARCHAR(50) NOT NULL, " +
                    "source_airport_code VARCHAR(10), " +
                    "destination_airport_code VARCHAR(10), " +
                    "aircraft_model VARCHAR(100), " +
                    "aircraft_model_id INT, " +
                    "departure_time TIMESTAMP NOT NULL, " +
                    "arrival_time TIMESTAMP NOT NULL, " +
                    "price DECIMAL(10, 2) NOT NULL, " +
                    "total_seats INT NOT NULL, " +
                    "available_seats INT NOT NULL, " +
                    "status VARCHAR(20) NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        }
    }

    @AfterAll
    static void tearDown() {
        DBConnection.resetConnectionSupplier();
    }

    @BeforeEach
    void seedSampleFlights() throws SQLException {
        flightDAO = new FlightDAO();
        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM flights");

            LocalDate baseDate = LocalDate.now().plusDays(2);
            String dep1 = baseDate.atTime(8, 30, 0).toString();
            String arr1 = baseDate.atTime(13, 45, 0).toString();

            String dep2 = baseDate.atTime(14, 0, 0).toString();
            String arr2 = baseDate.atTime(16, 15, 0).toString();

            String dep3 = baseDate.atTime(19, 30, 0).toString();
            String arr3 = baseDate.atTime(21, 15, 0).toString();

            String dep4 = baseDate.atTime(23, 30, 0).toString();
            String arr4 = baseDate.plusDays(1).atTime(2, 0, 0).toString();

            String sql = String.format("INSERT INTO flights (flight_number, airline, source, destination, source_airport_code, destination_airport_code, " +
                    "aircraft_model, departure_time, arrival_time, price, total_seats, available_seats, status) VALUES " +
                    "('AI-101', 'Air India', 'Delhi', 'London', 'DEL', 'LHR', 'Airbus A350', '%s', '%s', 35000.00, 300, 120, 'SCHEDULED'), " +
                    "('6E-202', 'IndiGo', 'Delhi', 'Mumbai', 'DEL', 'BOM', 'Airbus A320neo', '%s', '%s', 4500.00, 180, 50, 'SCHEDULED'), " +
                    "('UK-820', 'Vistara', 'Mumbai', 'Bangalore', 'BOM', 'BLR', 'Boeing 787-9', '%s', '%s', 6500.00, 250, 80, 'SCHEDULED'), " +
                    "('SG-505', 'SpiceJet', 'Delhi', 'Goa', 'DEL', 'GOI', 'Boeing 737 MAX 8', '%s', '%s', 5000.00, 189, 5, 'SCHEDULED')",
                    dep1, arr1, dep2, arr2, dep3, arr3, dep4, arr4);

            stmt.execute(sql);
        }
    }

    @Test
    void testFilterByManufacturer() throws SQLException {
        FlightFilterCriteria criteria = new FlightFilterCriteria();
        criteria.setManufacturer("Airbus");

        List<Flight> results = flightDAO.searchFlightsAdvanced(criteria);
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(f -> f.getAircraftModel().toLowerCase().contains("airbus")));
    }

    @Test
    void testFilterByBoeingManufacturer() throws SQLException {
        FlightFilterCriteria criteria = new FlightFilterCriteria();
        criteria.setManufacturer("Boeing");

        List<Flight> results = flightDAO.searchFlightsAdvanced(criteria);
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(f -> f.getAircraftModel().toLowerCase().contains("boeing")));
    }

    @Test
    void testFilterByPriceRange() throws SQLException {
        FlightFilterCriteria criteria = new FlightFilterCriteria();
        criteria.setMinPrice(BigDecimal.valueOf(4000));
        criteria.setMaxPrice(BigDecimal.valueOf(7000));

        List<Flight> results = flightDAO.searchFlightsAdvanced(criteria);
        assertEquals(3, results.size());
        assertFalse(results.stream().anyMatch(f -> f.getFlightNumber().equals("AI-101")));
    }

    @Test
    void testFilterByIataCode() throws SQLException {
        FlightFilterCriteria criteria = new FlightFilterCriteria();
        criteria.setSource("DEL");
        criteria.setDestination("LHR");

        List<Flight> results = flightDAO.searchFlightsAdvanced(criteria);
        assertEquals(1, results.size());
        assertEquals("AI-101", results.get(0).getFlightNumber());
        assertEquals("Airbus A350", results.get(0).getAircraftModel());
    }

    @Test
    void testFilterByTimeSlot() throws SQLException {
        FlightFilterCriteria criteria = new FlightFilterCriteria();
        criteria.setTimeSlot("MORNING"); // 06:00 to 12:00

        List<Flight> results = flightDAO.searchFlightsAdvanced(criteria);
        assertEquals(1, results.size());
        assertEquals("AI-101", results.get(0).getFlightNumber());
    }

    @Test
    void testFilterByAvailableSeats() throws SQLException {
        FlightFilterCriteria criteria = new FlightFilterCriteria();
        criteria.setMinAvailableSeats(60);

        List<Flight> results = flightDAO.searchFlightsAdvanced(criteria);
        assertEquals(2, results.size()); // AI-101 (120) and UK-820 (80)
    }

    @Test
    void testGetAllScheduledFlightsWithDetails() throws SQLException {
        List<Flight> all = flightDAO.getAllScheduledFlightsWithDetails();
        assertEquals(4, all.size());
    }

    @Test
    void testGetDistinctAirlines() throws SQLException {
        List<String> airlines = flightDAO.getDistinctAirlines();
        assertEquals(4, airlines.size());
        assertTrue(airlines.contains("Air India"));
        assertTrue(airlines.contains("IndiGo"));
    }
}

