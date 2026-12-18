package com.airline.service;

import com.airline.dao.BookingDAO;
import com.airline.dao.CancellationDAO;
import com.airline.dao.FlightDAO;
import com.airline.dao.ReschedulingDAO;
import com.airline.model.Booking;
import com.airline.model.CancellationQuote;
import com.airline.model.CancellationRecord;
import com.airline.model.FareBreakdown;
import com.airline.model.Flight;
import com.airline.model.Passenger;
import com.airline.model.PaymentMethod;
import com.airline.model.ReschedulingQuote;
import com.airline.model.ReschedulingRecord;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service managing customer reservations, PNR lookups, tiered cancellations, and flight rescheduling.
 */
public class BookingService {

    private final BookingDAO bookingDAO;
    private final CancellationDAO cancellationDAO;
    private final ReschedulingDAO reschedulingDAO;
    private final FlightDAO flightDAO;
    private CancellationPolicy cancellationPolicy;

    // Backend concurrency guard against double clicks and rapid duplicate submissions
    private static final java.util.Set<String> activeBookingKeys = java.util.Collections.synchronizedSet(new java.util.HashSet<>());

    public BookingService() {
        this.bookingDAO = new BookingDAO();
        this.cancellationDAO = new CancellationDAO();
        this.reschedulingDAO = new ReschedulingDAO();
        this.flightDAO = new FlightDAO();
        this.cancellationPolicy = new CancellationPolicy();
    }

    public BookingService(BookingDAO bookingDAO) {
        this.bookingDAO = bookingDAO;
        this.cancellationDAO = new CancellationDAO();
        this.reschedulingDAO = new ReschedulingDAO();
        this.flightDAO = new FlightDAO();
        this.cancellationPolicy = new CancellationPolicy();
    }

    public CancellationPolicy getCancellationPolicy() {
        return cancellationPolicy;
    }

    public void setCancellationPolicy(CancellationPolicy cancellationPolicy) {
        this.cancellationPolicy = cancellationPolicy;
    }

    /**
     * Calculates total fare based on flight price and number of passenger seats.
     */
    public BigDecimal calculateFare(BigDecimal flightPrice, int passengerCount) {
        if (flightPrice == null || passengerCount <= 0) {
            return BigDecimal.ZERO;
        }
        return flightPrice.multiply(BigDecimal.valueOf(passengerCount));
    }

    /**
     * Executes flight booking inside transactional boundaries.
     */
    public String bookFlight(int userId, int flightId, LocalDate travelDate, List<Passenger> passengers)
            throws SQLException, IllegalArgumentException, IllegalStateException {
        return bookFlight(userId, flightId, travelDate, passengers, null);
    }

    /**
     * Executes flight booking with transparent fare breakdown and coupon tracking inside transactional boundaries.
     */
    public String bookFlight(int userId, int flightId, LocalDate travelDate, List<Passenger> passengers,
                             FareBreakdown fareBreakdown)
            throws SQLException, IllegalArgumentException, IllegalStateException {
        validateBookingInputs(userId, flightId, travelDate, passengers);
        String lockKey = userId + ":" + flightId + ":" + travelDate;
        if (!activeBookingKeys.add(lockKey)) {
            throw new IllegalStateException("A booking transaction is already in progress for this flight. Please do not submit multiple requests.");
        }
        try {
            return bookingDAO.createBooking(userId, flightId, travelDate, passengers, fareBreakdown);
        } finally {
            activeBookingKeys.remove(lockKey);
        }
    }

    /**
     * Executes flight booking and payment within a single atomic database transaction.
     */
    public String bookFlightWithPayment(int userId, int flightId, LocalDate travelDate, List<Passenger> passengers,
                                        FareBreakdown fareBreakdown, PaymentMethod paymentMethod, PaymentService paymentService)
            throws SQLException, IllegalArgumentException, IllegalStateException {
        validateBookingInputs(userId, flightId, travelDate, passengers);
        if (paymentMethod == null) {
            paymentMethod = PaymentMethod.UPI;
        }

        String lockKey = userId + ":" + flightId + ":" + travelDate;
        if (!activeBookingKeys.add(lockKey)) {
            throw new IllegalStateException("A booking transaction is already in progress for this flight. Please do not submit multiple requests.");
        }
        try {
            return bookingDAO.createBooking(userId, flightId, travelDate, passengers, fareBreakdown, paymentMethod, paymentService);
        } finally {
            activeBookingKeys.remove(lockKey);
        }
    }

    private void validateBookingInputs(int userId, int flightId, LocalDate travelDate, List<Passenger> passengers) {
        if (userId <= 0) {
            throw new IllegalArgumentException("User session is required to book a flight.");
        }
        if (flightId <= 0) {
            throw new IllegalArgumentException("Please select a valid flight to book.");
        }
        if (travelDate == null) {
            throw new IllegalArgumentException("Travel date is required.");
        }
        if (travelDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Travel date cannot be in the past.");
        }
        if (passengers == null || passengers.isEmpty()) {
            throw new IllegalArgumentException("At least one passenger must be registered.");
        }

        for (int i = 0; i < passengers.size(); i++) {
            Passenger p = passengers.get(i);
            if (p.getName() == null || p.getName().trim().isEmpty()) {
                throw new IllegalArgumentException("Passenger #" + (i + 1) + " must have a valid full name.");
            }
            if (p.getAge() < 0 || p.getAge() > 125) {
                throw new IllegalArgumentException("Passenger #" + (i + 1) + " must have a realistic age (0 - 125).");
            }
        }
    }

    /**
     * Preview calculation for cancelling a booking without performing the cancellation.
     */
    public CancellationQuote getCancelQuote(String pnr) throws SQLException, IllegalArgumentException {
        if (pnr == null || pnr.trim().isEmpty()) {
            throw new IllegalArgumentException("PNR cannot be empty.");
        }
        Booking booking = bookingDAO.getBookingByPNR(pnr.trim());
        if (booking == null) {
            throw new IllegalArgumentException("Reservation with PNR " + pnr + " not found.");
        }
        if (booking.isCompleted()) {
            throw new IllegalStateException("Cannot cancel booking (PNR: " + pnr + "): The flight departure time has already passed. The journey is COMPLETED.");
        }
        if (booking.isCancelled()) {
            throw new IllegalStateException("Cannot cancel booking (PNR: " + pnr + "): This booking is already CANCELLED.");
        }
        LocalDateTime depTime = booking.getDepartureTime() != null ? booking.getDepartureTime() : LocalDateTime.now().plusDays(2);
        return cancellationPolicy.calculateQuote(booking.getTotalAmount(), depTime, LocalDateTime.now());
    }

    /**
     * Cancels a booking using the configurable tiered cancellation policy.
     */
    public CancellationRecord cancelBookingWithPolicy(String pnr, int userId, boolean isAdmin, String reason)
            throws SQLException, IllegalArgumentException, IllegalStateException {
        if (pnr == null || pnr.trim().isEmpty()) {
            throw new IllegalArgumentException("PNR cannot be empty.");
        }
        Booking booking = bookingDAO.getBookingByPNR(pnr.trim());
        if (booking == null) {
            throw new IllegalArgumentException("Reservation with PNR " + pnr + " not found.");
        }
        if (booking.isCompleted()) {
            throw new IllegalStateException("Cannot cancel booking (PNR: " + pnr + "): The flight departure time has already passed. The journey is COMPLETED.");
        }
        if (booking.isCancelled()) {
            throw new IllegalStateException("Cannot cancel booking (PNR: " + pnr + "): This booking is already CANCELLED.");
        }
        return bookingDAO.cancelBookingWithPolicy(pnr.trim(), userId, isAdmin, reason, cancellationPolicy);
    }

    /**
     * Legacy cancel method maintained for compatibility.
     */
    public boolean cancelBooking(String pnr) throws SQLException, IllegalArgumentException {
        if (pnr == null || pnr.trim().isEmpty()) {
            throw new IllegalArgumentException("PNR cannot be empty.");
        }
        Booking booking = bookingDAO.getBookingByPNR(pnr.trim());
        if (booking != null && booking.isCompleted()) {
            throw new IllegalStateException("Cannot cancel booking (PNR: " + pnr + "): The flight departure time has already passed. The journey is COMPLETED.");
        }
        return bookingDAO.cancelBooking(pnr.trim());
    }

    /**
     * Preview calculation for flight rescheduling without executing.
     */
    public ReschedulingQuote getRescheduleQuote(String pnr, int newFlightId) throws SQLException, IllegalArgumentException {
        if (pnr == null || pnr.trim().isEmpty()) {
            throw new IllegalArgumentException("PNR cannot be empty.");
        }
        Booking booking = bookingDAO.getBookingByPNR(pnr.trim());
        if (booking == null) {
            throw new IllegalArgumentException("Reservation with PNR " + pnr + " not found.");
        }
        if (booking.isCompleted()) {
            throw new IllegalStateException("Cannot reschedule booking (PNR: " + pnr + "): The flight departure time has already passed. The journey is COMPLETED.");
        }
        if (booking.isCancelled()) {
            throw new IllegalStateException("Cannot reschedule booking (PNR: " + pnr + "): This booking is CANCELLED.");
        }
        Flight newFlight = flightDAO.getById(newFlightId);
        if (newFlight == null) {
            throw new IllegalArgumentException("Target flight with ID " + newFlightId + " not found.");
        }

        BigDecimal newTotalFare = newFlight.getPrice().multiply(BigDecimal.valueOf(booking.getTotalPassengers()));
        BigDecimal fareDiff = newTotalFare.subtract(booking.getTotalAmount());

        return new ReschedulingQuote(
                booking.getTotalAmount(),
                newTotalFare,
                fareDiff,
                booking.getTotalPassengers(),
                booking.getFlightNumber(),
                newFlight.getFlightNumber()
        );
    }

    /**
     * Atomically executes flight rescheduling with inventory lock and history persistence.
     */
    public ReschedulingRecord rescheduleBooking(String pnr, int userId, boolean isAdmin, int newFlightId, LocalDate newTravelDate)
            throws SQLException, IllegalArgumentException, IllegalStateException {
        if (pnr == null || pnr.trim().isEmpty()) {
            throw new IllegalArgumentException("PNR cannot be empty.");
        }
        if (newFlightId <= 0) {
            throw new IllegalArgumentException("Valid new flight schedule must be chosen.");
        }
        Booking booking = bookingDAO.getBookingByPNR(pnr.trim());
        if (booking == null) {
            throw new IllegalArgumentException("Reservation with PNR " + pnr + " not found.");
        }
        if (booking.isCompleted()) {
            throw new IllegalStateException("Cannot reschedule booking (PNR: " + pnr + "): The flight departure time has already passed. The journey is COMPLETED.");
        }
        if (booking.isCancelled()) {
            throw new IllegalStateException("Cannot reschedule booking (PNR: " + pnr + "): This booking is CANCELLED.");
        }
        return bookingDAO.rescheduleBooking(pnr.trim(), userId, isAdmin, newFlightId, newTravelDate);
    }

    /**
     * Finds full booking details with passengers by PNR.
     */
    public Booking getBookingByPNR(String pnr) throws SQLException, IllegalArgumentException {
        if (pnr == null || pnr.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a valid PNR number.");
        }
        return bookingDAO.getBookingByPNR(pnr.trim());
    }

    /**
     * Retrieves all bookings for a user.
     */
    public List<Booking> getUserBookings(int userId) throws SQLException {
        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }
        return bookingDAO.getBookingsByUserId(userId);
    }

    /**
     * Retrieves all bookings across the platform for admin auditing.
     */
    public List<Booking> getAllBookings() throws SQLException {
        return bookingDAO.getAllBookings();
    }

    /**
     * Retrieves all cancellation audit records.
     */
    public List<CancellationRecord> getAllCancellations() throws SQLException {
        return cancellationDAO.getAllCancellations();
    }

    /**
     * Retrieves all rescheduling history records.
     */
    public List<ReschedulingRecord> getAllReschedulingHistory() throws SQLException {
        return reschedulingDAO.getAllReschedulingHistory();
    }
}
