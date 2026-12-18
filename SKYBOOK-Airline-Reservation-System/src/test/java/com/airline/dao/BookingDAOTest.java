package com.airline.dao;

import com.airline.model.Booking;
import com.airline.model.BookingStatus;
import com.airline.model.Flight;
import com.airline.model.FlightStatus;
import com.airline.model.Gender;
import com.airline.model.Passenger;
import com.airline.model.Role;
import com.airline.model.User;
import com.airline.util.DBConnection;
import com.airline.util.PasswordUtils;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BookingDAOTest {

    private static JdbcDataSource dataSource;
    private UserDAO userDAO;
    private FlightDAO flightDAO;
    private BookingDAO bookingDAO;

    @BeforeAll
    static void setupDatabase() throws SQLException {
        dataSource = new JdbcDataSource();
        // MySQL compatibility mode in H2
        dataSource.setURL(
                "jdbc:h2:mem:airline_test_db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1");
        dataSource.setUser("sa");
        dataSource.setPassword("");

        DBConnection.setCustomConnectionSupplier(() -> {
            try {
                return dataSource.getConnection();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });

        // Initialize in-memory tables
        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) NOT NULL UNIQUE, " +
                    "password_hash VARCHAR(255) NOT NULL, " +
                    "salt VARCHAR(32) NOT NULL, " +
                    "full_name VARCHAR(100) NOT NULL, " +
                    "email VARCHAR(100) NOT NULL UNIQUE, " +
                    "phone VARCHAR(20), " +
                    "role VARCHAR(20) NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            stmt.execute("CREATE TABLE flights (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "flight_number VARCHAR(20) NOT NULL UNIQUE, " +
                    "airline VARCHAR(50) NOT NULL, " +
                    "source VARCHAR(50) NOT NULL, " +
                    "destination VARCHAR(50) NOT NULL, " +
                    "aircraft_model VARCHAR(100), " +
                    "departure_time TIMESTAMP NOT NULL, " +
                    "arrival_time TIMESTAMP NOT NULL, " +
                    "price DECIMAL(10, 2) NOT NULL, " +
                    "total_seats INT NOT NULL, " +
                    "available_seats INT NOT NULL, " +
                    "status VARCHAR(20) NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            stmt.execute("CREATE TABLE bookings (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "pnr VARCHAR(10) NOT NULL UNIQUE, " +
                    "user_id INT NOT NULL, " +
                    "flight_id INT NOT NULL, " +
                    "booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "travel_date DATE NOT NULL, " +
                    "total_passengers INT NOT NULL, " +
                    "total_amount DECIMAL(10, 2) NOT NULL, " +
                    "status VARCHAR(20) NOT NULL, " +
                    "cancellation_date TIMESTAMP NULL)");

            stmt.execute("CREATE TABLE passengers (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "booking_id INT NOT NULL, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "age INT NOT NULL, " +
                    "gender VARCHAR(10) NOT NULL, " +
                    "seat_number VARCHAR(10), " +
                    "id_proof VARCHAR(50))");
        }
    }

    @AfterAll
    static void tearDown() {
        DBConnection.resetConnectionSupplier();
    }

    @BeforeEach
    void setupData() throws SQLException {
        userDAO = new UserDAO();
        flightDAO = new FlightDAO();
        bookingDAO = new BookingDAO();

        // Clear tables between tests
        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM passengers");
            stmt.execute("DELETE FROM bookings");
            stmt.execute("DELETE FROM flights");
            stmt.execute("DELETE FROM users");
        }
    }

    @Test
    void testUserRegistrationAndAuthentication() throws SQLException {
        User user = new User("alice", "", "", "Alice Smith", "alice@example.com", "9988776655", Role.CUSTOMER);
        boolean registered = userDAO.register(user, "password123");
        assertTrue(registered, "Registration should succeed");

        User authenticated = userDAO.authenticate("alice", "password123");
        assertNotNull(authenticated, "Authentication should succeed with correct credentials");
        assertEquals("Alice Smith", authenticated.getFullName());

        User failed = userDAO.authenticate("alice", "wrongpwd");
        assertNull(failed, "Authentication must fail for incorrect password");
    }

    @Test
    void testLegacySha256AuthenticationAndTransparentUpgrade() throws SQLException {
        // Insert a user with legacy SHA-256 hash (simulating existing v1 user)
        String salt = "d9f8e7c6b5a41320";
        String legacyHash = PasswordUtils.hashPasswordLegacySha256("admin123", salt);
        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO users (username, password_hash, salt, full_name, email, phone, role) " +
                                "VALUES ('legacy_admin', ?, ?, 'Legacy Admin', 'legacy@skybook.com', '1234567890', 'ADMIN')")) {
            stmt.setString(1, legacyHash);
            stmt.setString(2, salt);
            stmt.executeUpdate();
        }

        // 1. Authenticate with legacy password - must succeed
        User authenticated = userDAO.authenticate("legacy_admin", "admin123");
        assertNotNull(authenticated, "Legacy SHA-256 user must authenticate successfully");

        // 2. Verify that the stored hash in the database was transparently migrated to
        // PBKDF2
        User updated = userDAO.findByUsername("legacy_admin");
        assertNotNull(updated);
        assertTrue(updated.getPasswordHash().startsWith("PBKDF2$65536$"), "Stored hash must be upgraded to PBKDF2");

        // 3. Authenticate again - must succeed with PBKDF2
        User reAuth = userDAO.authenticate("legacy_admin", "admin123");
        assertNotNull(reAuth, "Subsequent authentication with upgraded PBKDF2 hash must succeed");
    }

    @Test
    void testTransactionalBookingAndSeatDecrement() throws SQLException {
        // Setup User
        User user = new User("bob", "", "", "Bob Hope", "bob@example.com", "9988776654", Role.CUSTOMER);
        userDAO.register(user, "pass123");

        // Setup Flight with 10 available seats at ₹5000 each
        Flight flight = new Flight(
                "AI-999", "Air India", "Delhi", "Mumbai",
                LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(2).plusHours(2),
                new BigDecimal("5000.00"), 10, 10, FlightStatus.SCHEDULED);
        flightDAO.addFlight(flight);

        // Book 3 passengers
        List<Passenger> passengers = List.of(
                new Passenger("Bob Hope", 35, Gender.MALE, "1A", "ID-111"),
                new Passenger("Jane Hope", 32, Gender.FEMALE, "1B", "ID-222"),
                new Passenger("Tim Hope", 8, Gender.MALE, "1C", "ID-333"));

        String pnr = bookingDAO.createBooking(user.getId(), flight.getId(), LocalDate.now().plusDays(2), passengers);
        assertNotNull(pnr, "PNR should be returned on successful booking");

        // Verify seats decremented from 10 to 7
        Flight updatedFlight = flightDAO.getById(flight.getId());
        assertEquals(7, updatedFlight.getAvailableSeats(), "Available seats must be decremented by 3");

        // Verify booking details
        Booking booking = bookingDAO.getBookingByPNR(pnr);
        assertNotNull(booking);
        assertEquals(pnr, booking.getPnr());
        assertEquals(3, booking.getTotalPassengers());
        assertEquals(new BigDecimal("15000.00"), booking.getTotalAmount(), "Total fare should be ₹5000 * 3 = ₹15000");
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(3, booking.getPassengers().size(), "Attached passenger list must match");
    }

    @Test
    void testTransactionalCancellationAndSeatRestoration() throws SQLException {
        User user = new User("charlie", "", "", "Charlie Brown", "charlie@example.com", "9988776653", Role.CUSTOMER);
        userDAO.register(user, "pass123");

        Flight flight = new Flight(
                "UK-101", "Vistara", "Bangalore", "Goa",
                LocalDateTime.now().plusDays(3), LocalDateTime.now().plusDays(3).plusHours(1),
                new BigDecimal("4000.00"), 5, 5, FlightStatus.SCHEDULED);
        flightDAO.addFlight(flight);

        List<Passenger> passengers = List.of(
                new Passenger("Charlie Brown", 28, Gender.MALE, "2A", "ID-444"),
                new Passenger("Snoopy", 5, Gender.MALE, "2B", "ID-555"));

        String pnr = bookingDAO.createBooking(user.getId(), flight.getId(), LocalDate.now().plusDays(3), passengers);
        assertEquals(3, flightDAO.getById(flight.getId()).getAvailableSeats());

        // Cancel the booking
        boolean cancelled = bookingDAO.cancelBooking(pnr);
        assertTrue(cancelled, "Cancellation should return true");

        // Verify seats restored from 3 back to 5
        Flight restoredFlight = flightDAO.getById(flight.getId());
        assertEquals(5, restoredFlight.getAvailableSeats(), "Seats must be restored to 5 upon cancellation");

        // Verify status changed to CANCELLED
        Booking updatedBooking = bookingDAO.getBookingByPNR(pnr);
        assertEquals(BookingStatus.CANCELLED, updatedBooking.getStatus());
        assertNotNull(updatedBooking.getCancellationDate());
    }

    @Test
    void testTransactionRollbackOnOverbooking() throws SQLException {
        User user = new User("david", "", "", "David Miller", "david@example.com", "9988776652", Role.CUSTOMER);
        userDAO.register(user, "pass123");

        // Flight with only 1 available seat
        Flight flight = new Flight(
                "6E-111", "IndiGo", "Chennai", "Kolkata",
                LocalDateTime.now().plusDays(4), LocalDateTime.now().plusDays(4).plusHours(2),
                new BigDecimal("3000.00"), 10, 1, FlightStatus.SCHEDULED
        );
        flightDAO.addFlight(flight);

        // Attempt to book 2 passengers when only 1 is available
        List<Passenger> passengers = List.of(
                new Passenger("Passenger 1", 25, Gender.MALE, null, null),
                new Passenger("Passenger 2", 24, Gender.FEMALE, null, null)
        );

        assertThrows(IllegalStateException.class, () -> {
            bookingDAO.createBooking(user.getId(), flight.getId(), LocalDate.now().plusDays(4), passengers);
        }, "Should throw IllegalStateException due to insufficient seats");

        // Verify flight seats remained at 1 (transaction rolled back)
        Flight checkFlight = flightDAO.getById(flight.getId());
        assertEquals(1, checkFlight.getAvailableSeats(), "Available seats must remain 1 after transaction rollback");

        // Verify no bookings were saved
        List<Booking> bookings = bookingDAO.getBookingsByUserId(user.getId());
        assertTrue(bookings.isEmpty(), "No booking records should exist after rollback");
    }
}
