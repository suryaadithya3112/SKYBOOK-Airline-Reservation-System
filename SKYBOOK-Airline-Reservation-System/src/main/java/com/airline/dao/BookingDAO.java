package com.airline.dao;

import com.airline.model.Booking;
import com.airline.model.BookingStatus;
import com.airline.model.CancellationQuote;
import com.airline.model.CancellationRecord;
import com.airline.model.FareBreakdown;
import com.airline.model.Gender;
import com.airline.model.Passenger;
import com.airline.model.Payment;
import com.airline.model.PaymentMethod;
import com.airline.model.PaymentStatus;
import com.airline.model.ReschedulingRecord;
import com.airline.service.CancellationPolicy;
import com.airline.service.PaymentService;
import com.airline.util.DBConnection;
import com.airline.util.PNRGenerator;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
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
 * Data Access Object for Booking and Reservation operations.
 * Implements strict ACID Transactions for seat reservations and cancellations.
 */
public class BookingDAO {

    /**
     * Creates a flight booking with multiple passengers inside an ACID JDBC transaction.
     * Decrements flight seat availability and ensures concurrency consistency with row locking.
     *
     * @param userId     ID of the booking customer
     * @param flightId   ID of the chosen flight
     * @param travelDate Travel date
     * @param passengers List of passengers to register
     * @return Generated PNR on success
     * @throws SQLException          on database errors
     * @throws IllegalStateException on insufficient seats or invalid state
     */
    public String createBooking(int userId, int flightId, LocalDate travelDate, List<Passenger> passengers)
            throws SQLException, IllegalStateException {
        return createBooking(userId, flightId, travelDate, passengers, null, null, null);
    }

    /**
     * Creates a flight booking with multiple passengers and fare breakdown inside an ACID JDBC transaction.
     */
    public String createBooking(int userId, int flightId, LocalDate travelDate, List<Passenger> passengers,
                                FareBreakdown fareBreakdown) throws SQLException, IllegalStateException {
        return createBooking(userId, flightId, travelDate, passengers, fareBreakdown, null, null);
    }

    /**
     * Creates a flight booking with passengers, fare breakdown, and payment transaction inside an ACID JDBC transaction.
     * Enforces payment simulation authorization prior to seat decrement and booking commitment.
     */
    public String createBooking(int userId, int flightId, LocalDate travelDate, List<Passenger> passengers,
                                FareBreakdown fareBreakdown, PaymentMethod paymentMethod, PaymentService paymentService)
            throws SQLException, IllegalStateException {

        if (passengers == null || passengers.isEmpty()) {
            throw new IllegalArgumentException("Booking must contain at least one passenger.");
        }

        int requestedSeats = passengers.size();
        String pnr = PNRGenerator.generatePNR();

        Connection conn = null;
        PreparedStatement checkFlightStmt = null;
        PreparedStatement updateSeatsStmt = null;
        PreparedStatement insertBookingStmt = null;
        PreparedStatement insertPassengerStmt = null;
        ResultSet rsFlight = null;
        ResultSet rsGeneratedKeys = null;

        try {
            conn = DBConnection.getConnection();
            // 1. Begin atomic transaction
            conn.setAutoCommit(false);

            // 2. Lock flight row and check available seats
            String checkFlightSql = "SELECT available_seats, price FROM flights WHERE id = ? FOR UPDATE";
            checkFlightStmt = conn.prepareStatement(checkFlightSql);
            checkFlightStmt.setInt(1, flightId);
            rsFlight = checkFlightStmt.executeQuery();

            if (!rsFlight.next()) {
                throw new IllegalStateException("Flight with ID " + flightId + " does not exist.");
            }

            int availableSeats = rsFlight.getInt("available_seats");
            BigDecimal price = rsFlight.getBigDecimal("price");

            if (availableSeats < requestedSeats) {
                throw new IllegalStateException("Insufficient seats available! Requested: " + requestedSeats +
                        ", Available: " + availableSeats);
            }

            // 2b. Validate payment simulation authorization before updating inventory
            if (paymentService != null && paymentService.isForceFailureForTesting()) {
                conn.rollback();
                throw new IllegalStateException("Payment Simulated Failure: Transaction declined by bank simulator.");
            }

            // 3. Compute total fare from breakdown or flight price
            BigDecimal totalAmount;
            if (fareBreakdown != null) {
                totalAmount = fareBreakdown.getFinalPayableAmount();
            } else {
                totalAmount = price.multiply(BigDecimal.valueOf(requestedSeats));
            }

            // 4. Decrement available seats on the flight
            String updateSeatsSql = "UPDATE flights SET available_seats = available_seats - ? WHERE id = ?";
            updateSeatsStmt = conn.prepareStatement(updateSeatsSql);
            updateSeatsStmt.setInt(1, requestedSeats);
            updateSeatsStmt.setInt(2, flightId);
            int updatedRows = updateSeatsStmt.executeUpdate();
            if (updatedRows == 0) {
                throw new SQLException("Failed to update seat inventory for flight " + flightId);
            }

            // 5. Insert booking header record
            String insertBookingSql = "INSERT INTO bookings (pnr, user_id, flight_id, travel_date, total_passengers, total_amount, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, 'CONFIRMED')";
            insertBookingStmt = conn.prepareStatement(insertBookingSql, Statement.RETURN_GENERATED_KEYS);
            insertBookingStmt.setString(1, pnr);
            insertBookingStmt.setInt(2, userId);
            insertBookingStmt.setInt(3, flightId);
            insertBookingStmt.setDate(4, Date.valueOf(travelDate));
            insertBookingStmt.setInt(5, requestedSeats);
            insertBookingStmt.setBigDecimal(6, totalAmount);
            insertBookingStmt.executeUpdate();

            rsGeneratedKeys = insertBookingStmt.getGeneratedKeys();
            if (!rsGeneratedKeys.next()) {
                throw new SQLException("Failed to obtain generated ID for booking with PNR " + pnr);
            }
            int bookingId = rsGeneratedKeys.getInt(1);

            // 6. Insert all passenger records
            String insertPassengerSql = "INSERT INTO passengers (booking_id, name, age, gender, seat_number, id_proof) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
            insertPassengerStmt = conn.prepareStatement(insertPassengerSql);

            for (Passenger p : passengers) {
                insertPassengerStmt.setInt(1, bookingId);
                insertPassengerStmt.setString(2, p.getName().trim());
                insertPassengerStmt.setInt(3, p.getAge());
                insertPassengerStmt.setString(4, p.getGender() != null ? p.getGender().name() : Gender.OTHER.name());
                insertPassengerStmt.setString(5, p.getSeatNumber());
                insertPassengerStmt.setString(6, p.getIdProof());
                insertPassengerStmt.addBatch();
            }
            insertPassengerStmt.executeBatch();

            // 7. If coupon was applied, record usage
            if (fareBreakdown != null && fareBreakdown.getAppliedCoupon() != null) {
                CouponDAO couponDAO = new CouponDAO();
                couponDAO.recordCouponUsage(conn, fareBreakdown.getAppliedCoupon().getId(),
                        userId, bookingId, fareBreakdown.getDiscountAmount());
                couponDAO.incrementUsageCount(conn, fareBreakdown.getAppliedCoupon().getId());
            }

            // 8. Record payment transaction in payments table within the same transaction
            if (paymentMethod != null) {
                String txRef = paymentService != null ? paymentService.generateTransactionReference() : "TXN-PAY-" + System.currentTimeMillis();
                Payment payment = new Payment(bookingId, txRef, paymentMethod, totalAmount, PaymentStatus.SUCCESS);
                payment.setNotes(PaymentService.DEMO_PAYMENT_DISCLAIMER);
                PaymentDAO paymentDAO = new PaymentDAO();
                boolean paymentSaved = paymentDAO.createPayment(conn, payment);
                if (!paymentSaved) {
                    throw new SQLException("Failed to record payment transaction for booking PNR: " + pnr);
                }
            }

            // 9. Commit atomic transaction
            conn.commit();
            return pnr;

        } catch (Exception e) {
            // 8. Rollback completely on error
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("[BookingDAO] Rollback failed: " + rollbackEx.getMessage());
                }
            }
            if (e instanceof IllegalStateException) {
                throw (IllegalStateException) e;
            }
            throw new SQLException("Transaction aborted: " + e.getMessage(), e);

        } finally {
            DBConnection.closeQuietly(rsFlight, rsGeneratedKeys, checkFlightStmt, updateSeatsStmt,
                    insertBookingStmt, insertPassengerStmt);
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    /**
     * Cancels an existing booking inside an ACID transaction with tiered refund calculation.
     */
    public CancellationRecord cancelBookingWithPolicy(String pnr, int userId, boolean isAdmin,
                                                     String reason, CancellationPolicy policy) throws SQLException {
        if (pnr == null || pnr.isBlank()) {
            throw new IllegalArgumentException("PNR cannot be empty.");
        }
        if (policy == null) {
            policy = new CancellationPolicy();
        }

        Connection conn = null;
        PreparedStatement checkBookingStmt = null;
        PreparedStatement checkFlightStmt = null;
        PreparedStatement updateBookingStmt = null;
        PreparedStatement restoreSeatsStmt = null;
        ResultSet rsBooking = null;
        ResultSet rsFlight = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Lock booking row
            String checkBookingSql = "SELECT id, user_id, flight_id, total_passengers, total_amount, status " +
                    "FROM bookings WHERE LOWER(pnr) = LOWER(?) FOR UPDATE";
            checkBookingStmt = conn.prepareStatement(checkBookingSql);
            checkBookingStmt.setString(1, pnr.trim());
            rsBooking = checkBookingStmt.executeQuery();

            if (!rsBooking.next()) {
                conn.rollback();
                throw new IllegalStateException("Booking with PNR " + pnr + " does not exist.");
            }

            int bookingId = rsBooking.getInt("id");
            int bookingUserId = rsBooking.getInt("user_id");
            int flightId = rsBooking.getInt("flight_id");
            int totalPassengers = rsBooking.getInt("total_passengers");
            BigDecimal totalAmount = rsBooking.getBigDecimal("total_amount");
            String status = rsBooking.getString("status");

            // 2. Validate ownership & status
            if (!isAdmin && bookingUserId != userId) {
                conn.rollback();
                throw new SecurityException("Unauthorized: You do not own this reservation.");
            }

            if ("CANCELLED".equalsIgnoreCase(status)) {
                conn.rollback();
                throw new IllegalStateException("This booking (PNR: " + pnr + ") is already cancelled.");
            }

            // 3. Get flight departure time to calculate policy refund
            LocalDateTime departureTime = LocalDateTime.now().plusHours(49); // default safe fallback
            try {
                String checkFlightSql = "SELECT departure_time FROM flights WHERE id = ? FOR UPDATE";
                checkFlightStmt = conn.prepareStatement(checkFlightSql);
                checkFlightStmt.setInt(1, flightId);
                rsFlight = checkFlightStmt.executeQuery();
                if (rsFlight.next() && rsFlight.getTimestamp("departure_time") != null) {
                    departureTime = rsFlight.getTimestamp("departure_time").toLocalDateTime();
                }
            } catch (SQLException ignored) {}

            if (departureTime != null && departureTime.isBefore(LocalDateTime.now())) {
                conn.rollback();
                throw new IllegalStateException("Cannot cancel booking: Flight departure time has already passed. The journey is COMPLETED.");
            }

            CancellationQuote quote = policy.calculateQuote(totalAmount, departureTime, LocalDateTime.now());

            // 4. Update booking status
            String updateBookingSql = "UPDATE bookings SET status = 'CANCELLED', cancellation_date = CURRENT_TIMESTAMP WHERE id = ?";
            updateBookingStmt = conn.prepareStatement(updateBookingSql);
            updateBookingStmt.setInt(1, bookingId);
            updateBookingStmt.executeUpdate();

            // 5. Restore flight seats
            String restoreSeatsSql = "UPDATE flights SET available_seats = available_seats + ? WHERE id = ?";
            restoreSeatsStmt = conn.prepareStatement(restoreSeatsSql);
            restoreSeatsStmt.setInt(1, totalPassengers);
            restoreSeatsStmt.setInt(2, flightId);
            restoreSeatsStmt.executeUpdate();

            // 6. Record in cancellation_records table (if table exists)
            CancellationRecord record = new CancellationRecord(
                    bookingId,
                    quote.getOriginalAmount(),
                    quote.getCancellationFee(),
                    quote.getRefundAmount(),
                    reason != null && !reason.isBlank() ? reason : "Customer Requested Cancellation"
            );
            record.setPnr(pnr);

            try {
                CancellationDAO cancellationDAO = new CancellationDAO();
                cancellationDAO.createCancellationRecord(conn, record);
            } catch (SQLException ignoreTableMissing) {
                // Ignore if running against bare legacy schema
            }

            conn.commit();
            return record;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("[BookingDAO] Cancel rollback failed: " + rollbackEx.getMessage());
                }
            }
            if (e instanceof IllegalStateException || e instanceof SecurityException || e instanceof IllegalArgumentException) {
                throw (RuntimeException) e;
            }
            throw new SQLException("Cancellation transaction aborted: " + e.getMessage(), e);

        } finally {
            DBConnection.closeQuietly(rsBooking, rsFlight, checkBookingStmt, checkFlightStmt, updateBookingStmt, restoreSeatsStmt);
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    /**
     * Cancels an existing booking inside an ACID transaction, restoring flight seat availability.
     * Maintained for backward compatibility.
     */
    public boolean cancelBooking(String pnr) throws SQLException {
        if (pnr == null || pnr.isBlank()) return false;
        try {
            CancellationRecord record = cancelBookingWithPolicy(pnr, 0, true, "Customer Requested Cancellation", new CancellationPolicy());
            return record != null;
        } catch (IllegalStateException | SecurityException ex) {
            return false;
        }
    }

    /**
     * Reschedules an existing booking to a new flight atomically with seat updates and history audit.
     */
    public ReschedulingRecord rescheduleBooking(String pnr, int userId, boolean isAdmin,
                                                int newFlightId, LocalDate newTravelDate) throws SQLException {
        if (pnr == null || pnr.isBlank()) {
            throw new IllegalArgumentException("PNR cannot be empty.");
        }
        if (newFlightId <= 0) {
            throw new IllegalArgumentException("Invalid target flight ID.");
        }

        Connection conn = null;
        PreparedStatement checkBookingStmt = null;
        PreparedStatement checkOldFlightStmt = null;
        PreparedStatement checkNewFlightStmt = null;
        PreparedStatement restoreOldSeatsStmt = null;
        PreparedStatement deductNewSeatsStmt = null;
        PreparedStatement updateBookingStmt = null;
        ResultSet rsBooking = null;
        ResultSet rsOldFlight = null;
        ResultSet rsNewFlight = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Lock existing booking row
            String checkBookingSql = "SELECT id, user_id, flight_id, travel_date, total_passengers, total_amount, status " +
                    "FROM bookings WHERE LOWER(pnr) = LOWER(?) FOR UPDATE";
            checkBookingStmt = conn.prepareStatement(checkBookingSql);
            checkBookingStmt.setString(1, pnr.trim());
            rsBooking = checkBookingStmt.executeQuery();

            if (!rsBooking.next()) {
                conn.rollback();
                throw new IllegalStateException("Booking with PNR " + pnr + " does not exist.");
            }

            int bookingId = rsBooking.getInt("id");
            int bookingUserId = rsBooking.getInt("user_id");
            int oldFlightId = rsBooking.getInt("flight_id");
            int totalPassengers = rsBooking.getInt("total_passengers");
            BigDecimal oldAmount = rsBooking.getBigDecimal("total_amount");
            String status = rsBooking.getString("status");

            if (!isAdmin && bookingUserId != userId) {
                conn.rollback();
                throw new SecurityException("Unauthorized: You do not own this reservation.");
            }

            if (!"CONFIRMED".equalsIgnoreCase(status)) {
                conn.rollback();
                throw new IllegalStateException("Only CONFIRMED bookings can be rescheduled. Current status: " + status);
            }

            if (newFlightId == oldFlightId) {
                conn.rollback();
                throw new IllegalArgumentException("The new flight cannot be the same as your currently booked flight.");
            }

            // 2. Lock and verify old flight
            String checkOldFlightSql = "SELECT source, destination, source_airport_code, destination_airport_code, departure_time, available_seats FROM flights WHERE id = ? FOR UPDATE";
            checkOldFlightStmt = conn.prepareStatement(checkOldFlightSql);
            checkOldFlightStmt.setInt(1, oldFlightId);
            rsOldFlight = checkOldFlightStmt.executeQuery();
            if (!rsOldFlight.next()) {
                conn.rollback();
                throw new IllegalStateException("Current flight schedule record not found.");
            }

            Timestamp oldDepTs = rsOldFlight.getTimestamp("departure_time");
            if (oldDepTs != null && oldDepTs.toLocalDateTime().isBefore(LocalDateTime.now())) {
                conn.rollback();
                throw new IllegalStateException("Cannot reschedule booking: Flight departure time has already passed. The journey is COMPLETED.");
            }

            String oldSource = rsOldFlight.getString("source");
            String oldDest = rsOldFlight.getString("destination");
            String oldSourceCode = rsOldFlight.getString("source_airport_code");
            String oldDestCode = rsOldFlight.getString("destination_airport_code");

            // 3. Lock and verify new flight
            String checkNewFlightSql = "SELECT flight_number, source, destination, source_airport_code, destination_airport_code, price, available_seats, status, departure_time " +
                    "FROM flights WHERE id = ? FOR UPDATE";
            checkNewFlightStmt = conn.prepareStatement(checkNewFlightSql);
            checkNewFlightStmt.setInt(1, newFlightId);
            rsNewFlight = checkNewFlightStmt.executeQuery();

            if (!rsNewFlight.next()) {
                conn.rollback();
                throw new IllegalStateException("Selected target flight (ID: " + newFlightId + ") does not exist.");
            }

            Timestamp newDepTs = rsNewFlight.getTimestamp("departure_time");
            if (newDepTs != null && newDepTs.toLocalDateTime().isBefore(LocalDateTime.now())) {
                conn.rollback();
                throw new IllegalStateException("Cannot reschedule to a flight that has already departed.");
            }

            String newFlightStatus = rsNewFlight.getString("status");
            if (!"SCHEDULED".equalsIgnoreCase(newFlightStatus)) {
                conn.rollback();
                throw new IllegalStateException("Selected flight is not scheduled for booking (Status: " + newFlightStatus + ").");
            }

            // Verify route matching (must be the exact same route)
            String newSource = rsNewFlight.getString("source");
            String newDest = rsNewFlight.getString("destination");
            String newSourceCode = rsNewFlight.getString("source_airport_code");
            String newDestCode = rsNewFlight.getString("destination_airport_code");

            boolean routeMatches = (oldSource != null && oldDest != null &&
                    oldSource.trim().equalsIgnoreCase(newSource != null ? newSource.trim() : "") &&
                    oldDest.trim().equalsIgnoreCase(newDest != null ? newDest.trim() : ""));
            if (!routeMatches && oldSourceCode != null && oldDestCode != null && newSourceCode != null && newDestCode != null) {
                routeMatches = oldSourceCode.trim().equalsIgnoreCase(newSourceCode.trim()) &&
                               oldDestCode.trim().equalsIgnoreCase(newDestCode.trim());
            }

            if (!routeMatches) {
                conn.rollback();
                throw new IllegalArgumentException("Cannot reschedule: Target flight route (" + newSource + " -> " + newDest +
                        ") does not match original booking route (" + oldSource + " -> " + oldDest + "). Rescheduling is only permitted on the same route.");
            }

            int newAvailableSeats = rsNewFlight.getInt("available_seats");
            if (newAvailableSeats < totalPassengers) {
                conn.rollback();
                throw new IllegalStateException("Selected flight has insufficient seats! Required: " + totalPassengers +
                        ", Available: " + newAvailableSeats);
            }

            BigDecimal newFlightPrice = rsNewFlight.getBigDecimal("price");
            BigDecimal newTotalAmount = newFlightPrice.multiply(BigDecimal.valueOf(totalPassengers));
            BigDecimal fareDifference = newTotalAmount.subtract(oldAmount);

            // 4. Restore seats on old flight
            String restoreOldSeatsSql = "UPDATE flights SET available_seats = available_seats + ? WHERE id = ?";
            restoreOldSeatsStmt = conn.prepareStatement(restoreOldSeatsSql);
            restoreOldSeatsStmt.setInt(1, totalPassengers);
            restoreOldSeatsStmt.setInt(2, oldFlightId);
            restoreOldSeatsStmt.executeUpdate();

            // 5. Deduct seats on new flight
            String deductNewSeatsSql = "UPDATE flights SET available_seats = available_seats - ? WHERE id = ?";
            deductNewSeatsStmt = conn.prepareStatement(deductNewSeatsSql);
            deductNewSeatsStmt.setInt(1, totalPassengers);
            deductNewSeatsStmt.setInt(2, newFlightId);
            deductNewSeatsStmt.executeUpdate();

            // 6. Update booking header with new flight and travel date
            LocalDate targetTravelDate = newTravelDate != null ? newTravelDate : LocalDate.now().plusDays(1);
            String updateBookingSql = "UPDATE bookings SET flight_id = ?, travel_date = ?, total_amount = ? WHERE id = ?";
            updateBookingStmt = conn.prepareStatement(updateBookingSql);
            updateBookingStmt.setInt(1, newFlightId);
            updateBookingStmt.setDate(2, Date.valueOf(targetTravelDate));
            updateBookingStmt.setBigDecimal(3, newTotalAmount);
            updateBookingStmt.setInt(4, bookingId);
            updateBookingStmt.executeUpdate();

            // 7. Insert audit record in rescheduling_history
            ReschedulingRecord record = new ReschedulingRecord(
                    bookingId, oldFlightId, newFlightId, oldAmount, newTotalAmount, fareDifference
            );
            record.setPnr(pnr);

            try {
                ReschedulingDAO reschedulingDAO = new ReschedulingDAO();
                reschedulingDAO.createReschedulingRecord(conn, record);
            } catch (SQLException ignoreTableMissing) {
                // Graceful fallback if testing on legacy schema
            }

            conn.commit();
            return record;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("[BookingDAO] Reschedule rollback failed: " + rollbackEx.getMessage());
                }
            }
            if (e instanceof IllegalStateException || e instanceof SecurityException || e instanceof IllegalArgumentException) {
                throw (RuntimeException) e;
            }
            throw new SQLException("Rescheduling transaction aborted: " + e.getMessage(), e);

        } finally {
            DBConnection.closeQuietly(rsBooking, rsOldFlight, rsNewFlight, checkBookingStmt,
                    checkOldFlightStmt, checkNewFlightStmt, restoreOldSeatsStmt, deductNewSeatsStmt, updateBookingStmt);
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    /**
     * Look up reservation details by PNR with joined flight information and passenger list.
     */
    private static final String BOOKINGS_SELECT_V2 = "SELECT b.id, b.pnr, b.user_id, b.flight_id, b.booking_date, b.travel_date, " +
            "b.total_passengers, b.total_amount, b.status, b.cancellation_date, " +
            "u.full_name AS user_name, u.email AS user_email, " +
            "f.flight_number, f.airline, f.source, f.destination, f.departure_time, f.arrival_time, f.price AS flight_price, f.aircraft_model " +
            "FROM bookings b " +
            "JOIN users u ON b.user_id = u.id " +
            "JOIN flights f ON b.flight_id = f.id ";

    private static final String BOOKINGS_SELECT_LEGACY = "SELECT b.id, b.pnr, b.user_id, b.flight_id, b.booking_date, b.travel_date, " +
            "b.total_passengers, b.total_amount, b.status, b.cancellation_date, " +
            "u.full_name AS user_name, u.email AS user_email, " +
            "f.flight_number, f.airline, f.source, f.destination, f.departure_time, f.arrival_time, f.price AS flight_price " +
            "FROM bookings b " +
            "JOIN users u ON b.user_id = u.id " +
            "JOIN flights f ON b.flight_id = f.id ";

    public Booking getBookingByPNR(String pnr) throws SQLException {
        if (pnr == null || pnr.trim().isEmpty()) {
            return null;
        }

        try {
            return queryBookingByPNR(BOOKINGS_SELECT_V2 + "WHERE LOWER(b.pnr) = LOWER(?)", pnr);
        } catch (SQLException ex) {
            return queryBookingByPNR(BOOKINGS_SELECT_LEGACY + "WHERE LOWER(b.pnr) = LOWER(?)", pnr);
        }
    }

    private Booking queryBookingByPNR(String sql, String pnr) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pnr.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Booking booking = mapResultSetToBooking(rs);
                    booking.setPassengers(getPassengersForBooking(conn, booking.getId()));
                    return booking;
                }
            }
        }
        return null;
    }

    /**
     * Retrieves all bookings created by a specific user.
     */
    public List<Booking> getBookingsByUserId(int userId) throws SQLException {
        try {
            return queryBookingsByUserId(BOOKINGS_SELECT_V2 + "WHERE b.user_id = ? ORDER BY b.booking_date DESC", userId);
        } catch (SQLException ex) {
            return queryBookingsByUserId(BOOKINGS_SELECT_LEGACY + "WHERE b.user_id = ? ORDER BY b.booking_date DESC", userId);
        }
    }

    private List<Booking> queryBookingsByUserId(String sql, int userId) throws SQLException {
        List<Booking> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Booking b = mapResultSetToBooking(rs);
                    b.setPassengers(getPassengersForBooking(conn, b.getId()));
                    list.add(b);
                }
            }
        }
        return list;
    }

    /**
     * Retrieves all bookings in the system for administrative view.
     */
    public List<Booking> getAllBookings() throws SQLException {
        try {
            return queryAllBookings(BOOKINGS_SELECT_V2 + "ORDER BY b.booking_date DESC");
        } catch (SQLException ex) {
            return queryAllBookings(BOOKINGS_SELECT_LEGACY + "ORDER BY b.booking_date DESC");
        }
    }

    private List<Booking> queryAllBookings(String sql) throws SQLException {
        List<Booking> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Booking b = mapResultSetToBooking(rs);
                b.setPassengers(getPassengersForBooking(conn, b.getId()));
                list.add(b);
            }
        }
        return list;
    }

    public List<Passenger> getPassengersForBooking(Connection conn, int bookingId) throws SQLException {
        List<Passenger> passengers = new ArrayList<>();
        String sql = "SELECT id, booking_id, name, age, gender, seat_number, id_proof FROM passengers WHERE booking_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookingId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    passengers.add(new Passenger(
                            rs.getInt("id"),
                            rs.getInt("booking_id"),
                            rs.getString("name"),
                            rs.getInt("age"),
                            Gender.fromString(rs.getString("gender")),
                            rs.getString("seat_number"),
                            rs.getString("id_proof")
                    ));
                }
            }
        }
        return passengers;
    }

    private Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        Timestamp bookingTs = rs.getTimestamp("booking_date");
        Date travelD = rs.getDate("travel_date");
        Timestamp cancelTs = rs.getTimestamp("cancellation_date");
        Timestamp depTs = rs.getTimestamp("departure_time");
        Timestamp arrTs = rs.getTimestamp("arrival_time");

        Booking b = new Booking(
                rs.getInt("id"),
                rs.getString("pnr"),
                rs.getInt("user_id"),
                rs.getInt("flight_id"),
                bookingTs != null ? bookingTs.toLocalDateTime() : null,
                travelD != null ? travelD.toLocalDate() : null,
                rs.getInt("total_passengers"),
                rs.getBigDecimal("total_amount"),
                BookingStatus.fromString(rs.getString("status")),
                cancelTs != null ? cancelTs.toLocalDateTime() : null
        );

        b.setUserName(rs.getString("user_name"));
        b.setUserEmail(rs.getString("user_email"));
        b.setFlightNumber(rs.getString("flight_number"));
        b.setAirline(rs.getString("airline"));
        b.setSource(rs.getString("source"));
        b.setDestination(rs.getString("destination"));
        b.setDepartureTime(depTs != null ? depTs.toLocalDateTime() : null);
        b.setArrivalTime(arrTs != null ? arrTs.toLocalDateTime() : null);
        b.setFlightPrice(rs.getBigDecimal("flight_price"));
        try {
            b.setAircraftModel(rs.getString("aircraft_model"));
        } catch (SQLException ignored) {}

        return b;
    }
}
