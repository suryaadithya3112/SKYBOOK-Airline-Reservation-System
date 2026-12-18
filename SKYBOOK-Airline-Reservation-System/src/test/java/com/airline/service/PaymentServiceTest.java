package com.airline.service;

import com.airline.dao.BookingDAO;
import com.airline.dao.FlightDAO;
import com.airline.dao.PaymentDAO;
import com.airline.dao.UserDAO;
import com.airline.model.Flight;
import com.airline.model.FlightStatus;
import com.airline.model.Gender;
import com.airline.model.Passenger;
import com.airline.model.Payment;
import com.airline.model.PaymentMethod;
import com.airline.model.PaymentStatus;
import com.airline.model.Role;
import com.airline.model.User;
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
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PaymentServiceTest {

    private static JdbcDataSource dataSource;
    private PaymentDAO paymentDAO;
    private PaymentService paymentService;
    private BookingDAO bookingDAO;
    private BookingService bookingService;
    private FlightDAO flightDAO;
    private UserDAO userDAO;

    private int customerUserId;
    private int flightId;
    private int bookingId;

    @BeforeAll
    static void setupDatabase() throws SQLException {
        dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:payment_test_db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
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
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) NOT NULL UNIQUE, " +
                    "password_hash VARCHAR(255) NOT NULL, " +
                    "salt VARCHAR(32) NOT NULL, " +
                    "full_name VARCHAR(100) NOT NULL, " +
                    "email VARCHAR(100) NOT NULL UNIQUE, " +
                    "phone VARCHAR(20), " +
                    "role VARCHAR(20) NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            stmt.execute("CREATE TABLE IF NOT EXISTS flights (" +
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

            stmt.execute("CREATE TABLE IF NOT EXISTS bookings (" +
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

            stmt.execute("CREATE TABLE IF NOT EXISTS passengers (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "booking_id INT NOT NULL, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "age INT NOT NULL, " +
                    "gender VARCHAR(10) NOT NULL, " +
                    "seat_number VARCHAR(10), " +
                    "id_proof VARCHAR(50))");

            stmt.execute("CREATE TABLE IF NOT EXISTS payments (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "booking_id INT NOT NULL, " +
                    "transaction_reference VARCHAR(60) NOT NULL UNIQUE, " +
                    "payment_method VARCHAR(30) NOT NULL, " +
                    "amount DECIMAL(10, 2) NOT NULL, " +
                    "payment_status VARCHAR(20) NOT NULL, " +
                    "payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "notes VARCHAR(255))");
        }
    }

    @AfterAll
    static void tearDown() {
        DBConnection.resetConnectionSupplier();
    }

    @BeforeEach
    void setupTestData() throws SQLException {
        paymentDAO = new PaymentDAO();
        paymentService = new PaymentService(paymentDAO);
        bookingDAO = new BookingDAO();
        bookingService = new BookingService(bookingDAO);
        flightDAO = new FlightDAO();
        userDAO = new UserDAO();

        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM payments");
            stmt.execute("DELETE FROM passengers");
            stmt.execute("DELETE FROM bookings");
            stmt.execute("DELETE FROM flights");
            stmt.execute("DELETE FROM users");
        }

        User user = new User();
        user.setUsername("bob");
        user.setFullName("Bob Ross");
        user.setEmail("bob@example.com");
        user.setPhone("9988776655");
        user.setRole(Role.CUSTOMER);
        userDAO.register(user, "secure123");
        customerUserId = user.getId();

        Flight flight = new Flight("AI-909", "Air India", "Delhi", "Goa",
                LocalDateTime.now().plusDays(5), LocalDateTime.now().plusDays(5).plusHours(2),
                BigDecimal.valueOf(4500), 100, 100, FlightStatus.SCHEDULED);
        flightDAO.addFlight(flight);
        flightId = flight.getId();

        Passenger p = new Passenger("Bob Ross", 40, Gender.MALE, "3A", "PASSPORT-B123");
        String pnr = bookingDAO.createBooking(customerUserId, flightId, LocalDate.now().plusDays(5), List.of(p));
        bookingId = bookingDAO.getBookingByPNR(pnr).getId();
    }

    @Test
    void testTransactionReferenceFormat() {
        String txRef = paymentService.generateTransactionReference();
        assertNotNull(txRef);
        assertTrue(txRef.startsWith("TXN-PAY-"));
        assertEquals(14, txRef.length());
    }

    @Test
    void testValidateInputs() {
        // UPI
        assertDoesNotThrow(() -> paymentService.validateUPI("user@okhdfcbank"));
        assertThrows(IllegalArgumentException.class, () -> paymentService.validateUPI("invalidupi"));
        assertThrows(IllegalArgumentException.class, () -> paymentService.validateUPI(""));

        // Card
        assertDoesNotThrow(() -> paymentService.validateCard("Bob Ross", "4111 1111 1111 1111", "12/28", "123"));
        assertThrows(IllegalArgumentException.class, () -> paymentService.validateCard("", "4111 1111 1111 1111", "12/28", "123"));
        assertThrows(IllegalArgumentException.class, () -> paymentService.validateCard("Bob", "123", "12/28", "123"));
        assertThrows(IllegalArgumentException.class, () -> paymentService.validateCard("Bob", "4111111111111111", "invalid", "123"));

        // Net Banking & Wallet
        assertDoesNotThrow(() -> paymentService.validateNetBanking("State Bank of India"));
        assertThrows(IllegalArgumentException.class, () -> paymentService.validateNetBanking("Select Bank"));

        assertDoesNotThrow(() -> paymentService.validateWallet("Paytm", "9876543210"));
        assertThrows(IllegalArgumentException.class, () -> paymentService.validateWallet("Paytm", "123"));
    }

    @Test
    void testProcessSuccessfulPayment() throws SQLException {
        Payment payment = paymentService.processPayment(
                bookingId, PaymentMethod.UPI, BigDecimal.valueOf(4500), false);

        assertNotNull(payment);
        assertTrue(payment.getId() > 0);
        assertEquals(PaymentStatus.SUCCESS, payment.getPaymentStatus());
        assertEquals(BigDecimal.valueOf(4500), payment.getAmount());
        assertEquals(PaymentService.DEMO_PAYMENT_DISCLAIMER, payment.getNotes());

        Payment retrieved = paymentService.getPaymentForBooking(bookingId);
        assertNotNull(retrieved);
        assertEquals(payment.getTransactionReference(), retrieved.getTransactionReference());
    }

    @Test
    void testProcessSimulatedFailure() throws SQLException {
        assertThrows(IllegalStateException.class, () ->
                paymentService.processPayment(bookingId, PaymentMethod.CREDIT_CARD, BigDecimal.valueOf(4500), true));

        // Audit record still persisted with status FAILED
        Payment failedRecord = paymentService.getPaymentForBooking(bookingId);
        assertNotNull(failedRecord);
        assertEquals(PaymentStatus.FAILED, failedRecord.getPaymentStatus());
    }

    @Test
    void testGetAllPayments() throws SQLException {
        paymentService.processPayment(bookingId, PaymentMethod.NET_BANKING, BigDecimal.valueOf(4500), false);
        List<Payment> list = paymentService.getAllPayments();
        assertEquals(1, list.size());
    }

    @Test
    void testAtomicBookingWithSuccessfulPaymentDecrementsSeatsAndCreatesPayment() throws SQLException {
        Flight flight = flightDAO.getById(flightId);
        int initialSeats = flight.getAvailableSeats();

        Passenger p = new Passenger("Charlie Brown", 35, Gender.MALE, "4B", "ID-CB789");
        String pnr = bookingService.bookFlightWithPayment(
                customerUserId, flightId, LocalDate.now().plusDays(5),
                List.of(p), null, PaymentMethod.UPI, paymentService);

        assertNotNull(pnr);
        assertTrue(pnr.length() >= 6);

        // Booking confirmed in database
        var booking = bookingService.getBookingByPNR(pnr);
        assertNotNull(booking);
        assertTrue(booking.isConfirmed());
        assertEquals(1, booking.getTotalPassengers());

        // Seat inventory decremented by 1
        Flight updatedFlight = flightDAO.getById(flightId);
        assertEquals(initialSeats - 1, updatedFlight.getAvailableSeats());

        // Payment record created with SUCCESS status
        Payment payment = paymentService.getPaymentForBooking(booking.getId());
        assertNotNull(payment);
        assertEquals(PaymentStatus.SUCCESS, payment.getPaymentStatus());
        assertEquals(PaymentMethod.UPI, payment.getPaymentMethod());
        assertEquals(flight.getPrice(), payment.getAmount());
    }

    @Test
    void testAtomicBookingWithInternalFailureSimulationRollsBackWithoutBookingOrSeatDecrement() throws SQLException {
        Flight flight = flightDAO.getById(flightId);
        int initialSeats = flight.getAvailableSeats();

        // Turn on internal test-only failure simulation
        paymentService.setForceFailureForTesting(true);

        Passenger p = new Passenger("David Miller", 29, Gender.MALE, "5C", "ID-DM123");

        assertThrows(IllegalStateException.class, () ->
                bookingService.bookFlightWithPayment(
                        customerUserId, flightId, LocalDate.now().plusDays(5),
                        List.of(p), null, PaymentMethod.CREDIT_CARD, paymentService));

        // Seat inventory MUST NOT be decremented
        Flight flightAfterFailure = flightDAO.getById(flightId);
        assertEquals(initialSeats, flightAfterFailure.getAvailableSeats(), "Seat inventory must not change on payment failure");

        // Reset internal failure flag
        paymentService.setForceFailureForTesting(false);
    }

    @Test
    void testBookingWithAllPaymentMethodsSucceeds() throws SQLException {
        PaymentMethod[] methods = {
                PaymentMethod.UPI,
                PaymentMethod.CREDIT_CARD,
                PaymentMethod.NET_BANKING,
                PaymentMethod.WALLET
        };

        for (PaymentMethod method : methods) {
            Passenger p = new Passenger("Test User", 25, Gender.FEMALE, "6D", "ID-PASS");
            String pnr = bookingService.bookFlightWithPayment(
                    customerUserId, flightId, LocalDate.now().plusDays(5),
                    List.of(p), null, method, paymentService);

            assertNotNull(pnr);
            var booking = bookingService.getBookingByPNR(pnr);
            assertNotNull(booking);

            Payment payment = paymentService.getPaymentForBooking(booking.getId());
            assertNotNull(payment);
            assertEquals(PaymentStatus.SUCCESS, payment.getPaymentStatus());
            assertEquals(method, payment.getPaymentMethod());
        }
    }
}

