package com.airline.service;

import com.airline.dao.BookingDAO;
import com.airline.dao.FlightDAO;
import com.airline.dao.UserDAO;
import com.airline.model.Booking;
import com.airline.model.CancellationQuote;
import com.airline.model.CancellationRecord;
import com.airline.model.Flight;
import com.airline.model.FlightStatus;
import com.airline.model.Gender;
import com.airline.model.Passenger;
import com.airline.model.ReschedulingQuote;
import com.airline.model.ReschedulingRecord;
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

public class CancellationAndReschedulingTest {

    private static JdbcDataSource dataSource;
    private BookingDAO bookingDAO;
    private FlightDAO flightDAO;
    private UserDAO userDAO;
    private BookingService bookingService;
    private CancellationPolicy policy;

    private int customerUserId;
    private int flightId1; // Base flight (price: 5000)
    private int flightId2; // Higher fare flight (price: 7000)
    private int flightId3; // Lower fare flight (price: 3500)

    @BeforeAll
    static void setupDatabase() throws SQLException {
        dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:cancel_resched_test_db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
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
                    "source_airport_code VARCHAR(10), " +
                    "destination_airport_code VARCHAR(10), " +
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

            stmt.execute("CREATE TABLE IF NOT EXISTS cancellation_records (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "booking_id INT NOT NULL UNIQUE, " +
                    "original_amount DECIMAL(10, 2) NOT NULL, " +
                    "cancellation_fee DECIMAL(10, 2) NOT NULL, " +
                    "refund_amount DECIMAL(10, 2) NOT NULL, " +
                    "refund_status VARCHAR(40) NOT NULL, " +
                    "cancellation_reason VARCHAR(255), " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            stmt.execute("CREATE TABLE IF NOT EXISTS rescheduling_history (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "booking_id INT NOT NULL, " +
                    "old_flight_id INT NOT NULL, " +
                    "new_flight_id INT NOT NULL, " +
                    "old_amount DECIMAL(10, 2) NOT NULL, " +
                    "new_amount DECIMAL(10, 2) NOT NULL, " +
                    "fare_difference DECIMAL(10, 2) NOT NULL, " +
                    "rescheduling_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "status VARCHAR(30) NOT NULL)");
        }
    }

    @AfterAll
    static void tearDown() {
        DBConnection.resetConnectionSupplier();
    }

    @BeforeEach
    void setupTestData() throws SQLException {
        bookingDAO = new BookingDAO();
        flightDAO = new FlightDAO();
        userDAO = new UserDAO();
        bookingService = new BookingService(bookingDAO);
        policy = new CancellationPolicy();

        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM rescheduling_history");
            stmt.execute("DELETE FROM cancellation_records");
            stmt.execute("DELETE FROM passengers");
            stmt.execute("DELETE FROM bookings");
            stmt.execute("DELETE FROM flights");
            stmt.execute("DELETE FROM users");
        }

        // Create sample customer
        User user = new User();
        user.setUsername("alice");
        user.setFullName("Alice Wonder");
        user.setEmail("alice@example.com");
        user.setPhone("9998887777");
        user.setRole(Role.CUSTOMER);
        userDAO.register(user, "password123");
        customerUserId = user.getId();

        // Flight 1: standard (price: 5000, seats: 100)
        Flight f1 = new Flight("AI-101", "Air India", "Delhi", "Mumbai",
                LocalDateTime.now().plusDays(3), LocalDateTime.now().plusDays(3).plusHours(2),
                BigDecimal.valueOf(5000), 100, 100, FlightStatus.SCHEDULED);
        f1.setAircraftModel("Airbus A350");
        f1.setSourceAirportCode("DEL");
        f1.setDestinationAirportCode("BOM");
        flightDAO.addFlight(f1);
        flightId1 = f1.getId();

        // Flight 2: higher price (price: 7000, seats: 100)
        Flight f2 = new Flight("UK-202", "Vistara", "Delhi", "Mumbai",
                LocalDateTime.now().plusDays(4), LocalDateTime.now().plusDays(4).plusHours(2),
                BigDecimal.valueOf(7000), 100, 100, FlightStatus.SCHEDULED);
        f2.setAircraftModel("Boeing 787-9");
        f2.setSourceAirportCode("DEL");
        f2.setDestinationAirportCode("BOM");
        flightDAO.addFlight(f2);
        flightId2 = f2.getId();

        // Flight 3: lower price (price: 3500, seats: 100)
        Flight f3 = new Flight("6E-303", "IndiGo", "Delhi", "Mumbai",
                LocalDateTime.now().plusDays(5), LocalDateTime.now().plusDays(5).plusHours(2),
                BigDecimal.valueOf(3500), 100, 100, FlightStatus.SCHEDULED);
        f3.setAircraftModel("Airbus A320neo");
        f3.setSourceAirportCode("DEL");
        f3.setDestinationAirportCode("BOM");
        flightDAO.addFlight(f3);
        flightId3 = f3.getId();
    }

    @Test
    void testCancellationPolicyTiers() {
        LocalDateTime now = LocalDateTime.now();
        BigDecimal total = BigDecimal.valueOf(10000.00);

        // > 48h before departure -> 90% refund, 10% fee
        CancellationQuote q1 = policy.calculateQuote(total, now.plusHours(50), now);
        assertEquals(0.90, q1.getRefundPercentage());
        assertEquals(new BigDecimal("9000.00"), q1.getRefundAmount());
        assertEquals(new BigDecimal("1000.00"), q1.getCancellationFee());

        // 24-48h before departure -> 75% refund, 25% fee
        CancellationQuote q2 = policy.calculateQuote(total, now.plusHours(30), now);
        assertEquals(0.75, q2.getRefundPercentage());
        assertEquals(new BigDecimal("7500.00"), q2.getRefundAmount());
        assertEquals(new BigDecimal("2500.00"), q2.getCancellationFee());

        // 6-24h before departure -> 50% refund, 50% fee
        CancellationQuote q3 = policy.calculateQuote(total, now.plusHours(12), now);
        assertEquals(0.50, q3.getRefundPercentage());
        assertEquals(new BigDecimal("5000.00"), q3.getRefundAmount());
        assertEquals(new BigDecimal("5000.00"), q3.getCancellationFee());

        // < 6h before departure -> 0% refund, 100% fee
        CancellationQuote q4 = policy.calculateQuote(total, now.plusHours(2), now);
        assertEquals(0.00, q4.getRefundPercentage());
        assertEquals(new BigDecimal("0.00"), q4.getRefundAmount());
        assertEquals(new BigDecimal("10000.00"), q4.getCancellationFee());
    }

    @Test
    void testCancelBookingWithPolicyRestoresSeatsAndPersistsRecord() throws SQLException {
        // Book 2 seats on flight 1 (100 -> 98)
        Passenger p1 = new Passenger("Alice", 25, Gender.FEMALE, "1A", "ID-1");
        Passenger p2 = new Passenger("Bob", 28, Gender.MALE, "1B", "ID-2");
        String pnr = bookingService.bookFlight(customerUserId, flightId1, LocalDate.now().plusDays(3), List.of(p1, p2));

        Flight afterBook = flightDAO.getById(flightId1);
        assertEquals(98, afterBook.getAvailableSeats());

        // Cancel booking
        CancellationRecord record = bookingService.cancelBookingWithPolicy(pnr, customerUserId, false, "Trip postponed");
        assertNotNull(record);
        assertEquals(new BigDecimal("10000.00"), record.getOriginalAmount());
        assertEquals(new BigDecimal("9000.00"), record.getRefundAmount()); // > 48h
        assertEquals(new BigDecimal("1000.00"), record.getCancellationFee());

        // Check seats restored on flight (98 -> 100)
        Flight afterCancel = flightDAO.getById(flightId1);
        assertEquals(100, afterCancel.getAvailableSeats());

        // Booking status is CANCELLED
        Booking b = bookingService.getBookingByPNR(pnr);
        assertEquals("CANCELLED", b.getStatus().name());

        // Cannot cancel twice
        assertThrows(IllegalStateException.class, () ->
                bookingService.cancelBookingWithPolicy(pnr, customerUserId, false, "Second cancel"));
    }

    @Test
    void testRescheduleToHigherFareFlightRequiresAdditionalPayment() throws SQLException {
        // Book 2 seats on Flight 1 (Total: 2 * 5000 = 10,000)
        Passenger p1 = new Passenger("Alice", 25, Gender.FEMALE, "1A", "ID-1");
        Passenger p2 = new Passenger("Bob", 28, Gender.MALE, "1B", "ID-2");
        String pnr = bookingService.bookFlight(customerUserId, flightId1, LocalDate.now().plusDays(3), List.of(p1, p2));

        // Reschedule to Flight 2 (price: 7000, Total: 14,000 -> Diff: +4000)
        ReschedulingQuote quote = bookingService.getRescheduleQuote(pnr, flightId2);
        assertTrue(quote.isAdditionalPaymentRequired());
        assertEquals(new BigDecimal("4000.00"), quote.getFareDifference());

        ReschedulingRecord reschedRecord = bookingService.rescheduleBooking(
                pnr, customerUserId, false, flightId2, LocalDate.now().plusDays(4));

        assertNotNull(reschedRecord);
        assertEquals(new BigDecimal("10000.00"), reschedRecord.getOldAmount());
        assertEquals(new BigDecimal("14000.00"), reschedRecord.getNewAmount());
        assertEquals(new BigDecimal("4000.00"), reschedRecord.getFareDifference());

        // Old flight seats restored: 98 -> 100
        Flight oldFlight = flightDAO.getById(flightId1);
        assertEquals(100, oldFlight.getAvailableSeats());

        // New flight seats deducted: 100 -> 98
        Flight newFlight = flightDAO.getById(flightId2);
        assertEquals(98, newFlight.getAvailableSeats());

        // Booking updated to new flight and new total
        Booking updated = bookingService.getBookingByPNR(pnr);
        assertEquals(flightId2, updated.getFlightId());
        assertEquals(new BigDecimal("14000.00"), updated.getTotalAmount());
    }

    @Test
    void testRescheduleToLowerFareFlightYieldsRefund() throws SQLException {
        // Book 2 seats on Flight 1 (Total: 10,000)
        Passenger p1 = new Passenger("Alice", 25, Gender.FEMALE, "1A", "ID-1");
        Passenger p2 = new Passenger("Bob", 28, Gender.MALE, "1B", "ID-2");
        String pnr = bookingService.bookFlight(customerUserId, flightId1, LocalDate.now().plusDays(3), List.of(p1, p2));

        // Reschedule to Flight 3 (price: 3500, Total: 7000 -> Diff: -3000)
        ReschedulingQuote quote = bookingService.getRescheduleQuote(pnr, flightId3);
        assertTrue(quote.isRefundDue());
        assertEquals(new BigDecimal("-3000.00"), quote.getFareDifference());

        ReschedulingRecord reschedRecord = bookingService.rescheduleBooking(
                pnr, customerUserId, false, flightId3, LocalDate.now().plusDays(5));

        assertNotNull(reschedRecord);
        assertEquals(new BigDecimal("-3000.00"), reschedRecord.getFareDifference());

        // Check seat updates
        assertEquals(100, flightDAO.getById(flightId1).getAvailableSeats());
        assertEquals(98, flightDAO.getById(flightId3).getAvailableSeats());
    }

    @Test
    void testPreventRescheduleToSameFlight() throws SQLException {
        Passenger p1 = new Passenger("Alice", 25, Gender.FEMALE, "1A", "ID-1");
        String pnr = bookingService.bookFlight(customerUserId, flightId1, LocalDate.now().plusDays(3), List.of(p1));

        assertThrows(IllegalArgumentException.class, () ->
                bookingService.rescheduleBooking(pnr, customerUserId, false, flightId1, LocalDate.now().plusDays(3)));
    }

    @Test
    void testCompletedBookingStatusForPastDeparture() throws SQLException {
        // Create past flight
        Flight pastFlight = new Flight("PAST-99", "Air India", "Delhi", "Mumbai",
                LocalDateTime.now().minusDays(2), LocalDateTime.now().minusDays(2).plusHours(2),
                BigDecimal.valueOf(4000), 100, 100, FlightStatus.SCHEDULED);
        pastFlight.setSourceAirportCode("DEL");
        pastFlight.setDestinationAirportCode("BOM");
        flightDAO.addFlight(pastFlight);

        Passenger p1 = new Passenger("Alice", 25, Gender.FEMALE, "1A", "ID-1");
        // Create booking with past travel date
        String pnr = bookingDAO.createBooking(customerUserId, pastFlight.getId(), LocalDate.now().minusDays(2), List.of(p1));

        Booking booking = bookingService.getBookingByPNR(pnr);
        assertNotNull(booking);
        assertEquals(com.airline.model.BookingStatus.COMPLETED, booking.getStatus());
        assertTrue(booking.isCompleted());
        assertFalse(booking.isConfirmed());
    }

    @Test
    void testRejectCancellationForCompletedBooking() throws SQLException {
        Flight pastFlight = new Flight("PAST-98", "Air India", "Delhi", "Mumbai",
                LocalDateTime.now().minusDays(1), LocalDateTime.now().minusDays(1).plusHours(2),
                BigDecimal.valueOf(4000), 100, 100, FlightStatus.SCHEDULED);
        pastFlight.setSourceAirportCode("DEL");
        pastFlight.setDestinationAirportCode("BOM");
        flightDAO.addFlight(pastFlight);

        Passenger p1 = new Passenger("Alice", 25, Gender.FEMALE, "1A", "ID-1");
        String pnr = bookingDAO.createBooking(customerUserId, pastFlight.getId(), LocalDate.now().minusDays(1), List.of(p1));

        assertThrows(IllegalStateException.class, () ->
                bookingService.cancelBookingWithPolicy(pnr, customerUserId, false, "Test"));

        assertThrows(IllegalStateException.class, () ->
                bookingService.cancelBooking(pnr));
    }

    @Test
    void testRejectReschedulingForCompletedBooking() throws SQLException {
        Flight pastFlight = new Flight("PAST-97", "Air India", "Delhi", "Mumbai",
                LocalDateTime.now().minusDays(1), LocalDateTime.now().minusDays(1).plusHours(2),
                BigDecimal.valueOf(4000), 100, 100, FlightStatus.SCHEDULED);
        pastFlight.setSourceAirportCode("DEL");
        pastFlight.setDestinationAirportCode("BOM");
        flightDAO.addFlight(pastFlight);

        Passenger p1 = new Passenger("Alice", 25, Gender.FEMALE, "1A", "ID-1");
        String pnr = bookingDAO.createBooking(customerUserId, pastFlight.getId(), LocalDate.now().minusDays(1), List.of(p1));

        assertThrows(IllegalStateException.class, () ->
                bookingService.rescheduleBooking(pnr, customerUserId, false, flightId2, LocalDate.now().plusDays(4)));
    }

    @Test
    void testReschedulingOnlyReturnsSameRouteFlights() throws SQLException {
        // Seed an unrelated route: Mumbai -> Bangalore
        Flight diffRoute = new Flight("DIFF-55", "IndiGo", "Mumbai", "Bangalore",
                LocalDateTime.now().plusDays(4), LocalDateTime.now().plusDays(4).plusHours(2),
                BigDecimal.valueOf(3000), 100, 100, FlightStatus.SCHEDULED);
        diffRoute.setSourceAirportCode("BOM");
        diffRoute.setDestinationAirportCode("BLR");
        flightDAO.addFlight(diffRoute);

        FlightService flightService = new FlightService(flightDAO);
        List<Flight> alternatives = flightService.getAlternativeFlightsForReschedule(flightId1, 1);

        assertFalse(alternatives.isEmpty());
        for (Flight f : alternatives) {
            assertEquals("Delhi", f.getSource());
            assertEquals("Mumbai", f.getDestination());
            assertNotEquals(flightId1, f.getId());
            assertNotEquals("DIFF-55", f.getFlightNumber());
        }
    }

    @Test
    void testRejectReschedulingToDifferentRouteInBackend() throws SQLException {
        // Seed an unrelated route: Bangalore -> Kolkata
        Flight diffRoute = new Flight("DIFF-88", "IndiGo", "Bangalore", "Kolkata",
                LocalDateTime.now().plusDays(4), LocalDateTime.now().plusDays(4).plusHours(2),
                BigDecimal.valueOf(3000), 100, 100, FlightStatus.SCHEDULED);
        diffRoute.setSourceAirportCode("BLR");
        diffRoute.setDestinationAirportCode("CCU");
        flightDAO.addFlight(diffRoute);

        Passenger p1 = new Passenger("Alice", 25, Gender.FEMALE, "1A", "ID-1");
        String pnr = bookingService.bookFlight(customerUserId, flightId1, LocalDate.now().plusDays(3), List.of(p1));

        // Attempting to reschedule DEL -> BOM booking to BLR -> CCU flight must fail in backend
        assertThrows(IllegalArgumentException.class, () ->
                bookingService.rescheduleBooking(pnr, customerUserId, false, diffRoute.getId(), LocalDate.now().plusDays(4)));
    }
}
