package com.airline.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Booking entity representing a confirmed or cancelled flight reservation.
 */
public class Booking {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private int id;
    private String pnr;
    private int userId;
    private int flightId;
    private LocalDateTime bookingDate;
    private LocalDate travelDate;
    private int totalPassengers;
    private BigDecimal totalAmount;
    private BookingStatus status;
    private LocalDateTime cancellationDate;

    // Joined / Presentation fields
    private String userName;
    private String userEmail;
    private String flightNumber;
    private String airline;
    private String source;
    private String destination;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private BigDecimal flightPrice;
    private String aircraftModel;
    private List<Passenger> passengers = new ArrayList<>();

    public Booking() {
        this.status = BookingStatus.CONFIRMED;
    }

    public Booking(int id, String pnr, int userId, int flightId, LocalDateTime bookingDate,
                   LocalDate travelDate, int totalPassengers, BigDecimal totalAmount,
                   BookingStatus status, LocalDateTime cancellationDate) {
        this.id = id;
        this.pnr = pnr;
        this.userId = userId;
        this.flightId = flightId;
        this.bookingDate = bookingDate;
        this.travelDate = travelDate;
        this.totalPassengers = totalPassengers;
        this.totalAmount = totalAmount;
        this.status = status;
        this.cancellationDate = cancellationDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getFlightId() {
        return flightId;
    }

    public void setFlightId(int flightId) {
        this.flightId = flightId;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public void setTravelDate(LocalDate travelDate) {
        this.travelDate = travelDate;
    }

    public int getTotalPassengers() {
        return totalPassengers;
    }

    public void setTotalPassengers(int totalPassengers) {
        this.totalPassengers = totalPassengers;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BookingStatus getStatus() {
        if (status == BookingStatus.CONFIRMED) {
            LocalDateTime now = LocalDateTime.now();
            if (departureTime != null && departureTime.isBefore(now)) {
                return BookingStatus.COMPLETED;
            } else if (departureTime == null && travelDate != null && travelDate.isBefore(LocalDate.now())) {
                return BookingStatus.COMPLETED;
            }
        }
        return status;
    }

    public BookingStatus getRawStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public LocalDateTime getCancellationDate() {
        return cancellationDate;
    }

    public void setCancellationDate(LocalDateTime cancellationDate) {
        this.cancellationDate = cancellationDate;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getAirline() {
        return airline;
    }

    public void setAirline(String airline) {
        this.airline = airline;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalDateTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public BigDecimal getFlightPrice() {
        return flightPrice;
    }

    public void setFlightPrice(BigDecimal flightPrice) {
        this.flightPrice = flightPrice;
    }

    public String getAircraftModel() {
        return aircraftModel != null ? aircraftModel : "Airbus A320";
    }

    public void setAircraftModel(String aircraftModel) {
        this.aircraftModel = aircraftModel;
    }

    public List<Passenger> getPassengers() {
        return passengers;
    }

    public void setPassengers(List<Passenger> passengers) {
        this.passengers = passengers;
    }

    // UI Formatting Helpers
    public String getFormattedTravelDate() {
        return travelDate != null ? travelDate.format(DATE_FORMAT) : "";
    }

    public String getFormattedBookingDate() {
        return bookingDate != null ? bookingDate.format(DATETIME_FORMAT) : "";
    }

    public String getRoute() {
        if (source != null && destination != null) {
            return source + " -> " + destination;
        }
        return "N/A";
    }

    public boolean isConfirmed() {
        return getStatus() == BookingStatus.CONFIRMED;
    }

    public boolean isCompleted() {
        return getStatus() == BookingStatus.COMPLETED;
    }

    public boolean isCancelled() {
        return status == BookingStatus.CANCELLED;
    }

    @Override
    public String toString() {
        return "PNR: " + pnr + " (" + status + ") - Flight: " + flightNumber + " [" + totalPassengers + " passengers, ₹" + totalAmount + "]";
    }
}
