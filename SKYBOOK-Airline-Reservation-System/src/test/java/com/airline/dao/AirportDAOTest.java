package com.airline.dao;

import com.airline.model.Airport;
import com.airline.util.DBConnection;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AirportDAOTest {

    private static JdbcDataSource dataSource;
    private AirportDAO airportDAO;

    @BeforeAll
    static void setupDatabase() throws SQLException {
        dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:airport_test_db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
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
            stmt.execute("CREATE TABLE IF NOT EXISTS airports (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "airport_code VARCHAR(10) NOT NULL UNIQUE, " +
                    "airport_name VARCHAR(150) NOT NULL, " +
                    "city VARCHAR(100) NOT NULL, " +
                    "country VARCHAR(100) NOT NULL, " +
                    "terminal_information VARCHAR(100), " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        }
    }

    @AfterAll
    static void tearDown() {
        DBConnection.resetConnectionSupplier();
    }

    @BeforeEach
    void cleanTables() throws SQLException {
        airportDAO = new AirportDAO();
        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM airports");
        }
    }

    @Test
    void testCreateAndRetrieveAirport() throws SQLException {
        Airport airport = new Airport("HYD", "Rajiv Gandhi International Airport", "Hyderabad", "India", "Terminal 1");
        boolean created = airportDAO.createAirport(airport);

        assertTrue(created);
        assertTrue(airport.getId() > 0);

        Airport fetched = airportDAO.getById(airport.getId());
        assertNotNull(fetched);
        assertEquals("HYD", fetched.getAirportCode());
        assertEquals("Hyderabad", fetched.getCity());
        assertEquals("India", fetched.getCountry());
    }

    @Test
    void testGetByCodeCaseInsensitive() throws SQLException {
        airportDAO.createAirport(new Airport("DEL", "Indira Gandhi Intl", "Delhi", "India", "Terminal 3"));

        Airport fetched = airportDAO.getByCode("del");
        assertNotNull(fetched);
        assertEquals("DEL", fetched.getAirportCode());
        assertEquals("Delhi", fetched.getCity());
    }

    @Test
    void testSearchAirports() throws SQLException {
        airportDAO.createAirport(new Airport("DEL", "Indira Gandhi Intl", "Delhi", "India", "T3"));
        airportDAO.createAirport(new Airport("BOM", "Chhatrapati Shivaji", "Mumbai", "India", "T2"));
        airportDAO.createAirport(new Airport("DXB", "Dubai International", "Dubai", "UAE", "T3"));

        List<Airport> matches = airportDAO.searchAirports("Dubai");
        assertEquals(1, matches.size());
        assertEquals("DXB", matches.get(0).getAirportCode());

        List<Airport> codeMatches = airportDAO.searchAirports("BOM");
        assertEquals(1, codeMatches.size());
        assertEquals("Mumbai", codeMatches.get(0).getCity());
    }

    @Test
    void testUpdateAirport() throws SQLException {
        Airport airport = new Airport("BLR", "HAL Airport", "Bengaluru", "India", "T1");
        airportDAO.createAirport(airport);

        airport.setAirportName("Kempegowda International Airport");
        airport.setTerminalInformation("Terminal 1 & 2");
        boolean updated = airportDAO.updateAirport(airport);

        assertTrue(updated);
        Airport fetched = airportDAO.getById(airport.getId());
        assertEquals("Kempegowda International Airport", fetched.getAirportName());
        assertEquals("Terminal 1 & 2", fetched.getTerminalInformation());
    }

    @Test
    void testDeleteAirport() throws SQLException {
        Airport airport = new Airport("GOI", "Dabolim Airport", "Goa", "India", "T1");
        airportDAO.createAirport(airport);

        boolean deleted = airportDAO.deleteAirport(airport.getId());
        assertTrue(deleted);
        assertNull(airportDAO.getById(airport.getId()));
    }

    @Test
    void testGetAllAirportsSortedByCode() throws SQLException {
        airportDAO.createAirport(new Airport("HYD", "Rajiv Gandhi", "Hyderabad", "India", "T1"));
        airportDAO.createAirport(new Airport("BOM", "Chhatrapati Shivaji", "Mumbai", "India", "T2"));
        airportDAO.createAirport(new Airport("DEL", "Indira Gandhi", "Delhi", "India", "T3"));
        airportDAO.createAirport(new Airport("BLR", "Kempegowda", "Bengaluru", "India", "T1"));

        List<Airport> airports = airportDAO.getAllAirports();
        assertEquals(4, airports.size());
        assertEquals("BLR", airports.get(0).getAirportCode());
        assertEquals("BOM", airports.get(1).getAirportCode());
        assertEquals("DEL", airports.get(2).getAirportCode());
        assertEquals("HYD", airports.get(3).getAirportCode());
    }
}

