package com.airline.model;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Flight entity representing a scheduled flight.
 * Upgraded in V2.0 with aircraft model and IATA airport codes.
 */
public class Flight {
    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
    private static final DateTimeFormatter TIME_ONLY_FORMAT = DateTimeFormatter.ofPattern("hh:mm a");

    private int id;
    private String flightNumber;
    private String airline;
    private String source;
    private String destination;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private BigDecimal price;
    private int totalSeats;
    private int availableSeats;
    private FlightStatus status;
    private LocalDateTime createdAt;

    // V2.0 Features: Aircraft Model and Airport Codes
    private Integer aircraftModelId;
    private String aircraftModel;
    private String aircraftManufacturer;
    private String sourceAirportCode;
    private String destinationAirportCode;

    public Flight() {
        this.status = FlightStatus.SCHEDULED;
    }

    public Flight(int id, String flightNumber, String airline, String source, String destination,
                  LocalDateTime departureTime, LocalDateTime arrivalTime, BigDecimal price,
                  int totalSeats, int availableSeats, FlightStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Flight(String flightNumber, String airline, String source, String destination,
                  LocalDateTime departureTime, LocalDateTime arrivalTime, BigDecimal price,
                  int totalSeats, int availableSeats, FlightStatus status) {
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.status = status;
    }

    public Flight(int id, String flightNumber, String airline, String source, String destination,
                  String sourceAirportCode, String destinationAirportCode, String aircraftModel,
                  Integer aircraftModelId, LocalDateTime departureTime, LocalDateTime arrivalTime,
                  BigDecimal price, int totalSeats, int availableSeats, FlightStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.source = source;
        this.destination = destination;
        this.sourceAirportCode = sourceAirportCode;
        this.destinationAirportCode = destinationAirportCode;
        this.aircraftModel = aircraftModel;
        this.aircraftModelId = aircraftModelId;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }

    public FlightStatus getStatus() {
        return status;
    }

    public void setStatus(FlightStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getAircraftModelId() {
        return aircraftModelId;
    }

    public void setAircraftModelId(Integer aircraftModelId) {
        this.aircraftModelId = aircraftModelId;
    }

    public String getAircraftModel() {
        return aircraftModel != null && !aircraftModel.isBlank() ? aircraftModel : "Boeing 737-800";
    }

    public void setAircraftModel(String aircraftModel) {
        this.aircraftModel = aircraftModel;
    }

    public String getAircraftManufacturer() {
        if (aircraftManufacturer != null && !aircraftManufacturer.isBlank()) {
            return aircraftManufacturer;
        }
        String model = getAircraftModel().toLowerCase();
        if (model.contains("airbus")) return "Airbus";
        if (model.contains("boeing")) return "Boeing";
        return "Commercial";
    }

    public void setAircraftManufacturer(String aircraftManufacturer) {
        this.aircraftManufacturer = aircraftManufacturer;
    }

    public String getSourceAirportCode() {
        return sourceAirportCode;
    }

    public void setSourceAirportCode(String sourceAirportCode) {
        this.sourceAirportCode = sourceAirportCode != null ? sourceAirportCode.toUpperCase().trim() : null;
    }

    public String getDestinationAirportCode() {
        return destinationAirportCode;
    }

    public void setDestinationAirportCode(String destinationAirportCode) {
        this.destinationAirportCode = destinationAirportCode != null ? destinationAirportCode.toUpperCase().trim() : null;
    }

    // UI Helper properties
    public String getFormattedDeparture() {
        return departureTime != null ? departureTime.format(DISPLAY_FORMAT) : "";
    }

    public String getFormattedArrival() {
        return arrivalTime != null ? arrivalTime.format(DISPLAY_FORMAT) : "";
    }

    public String getDepartureTimeOnly() {
        return departureTime != null ? departureTime.format(TIME_ONLY_FORMAT) : "";
    }

    public String getArrivalTimeOnly() {
        return arrivalTime != null ? arrivalTime.format(TIME_ONLY_FORMAT) : "";
    }

    public String getDurationFormatted() {
        if (departureTime == null || arrivalTime == null) return "N/A";
        Duration d = Duration.between(departureTime, arrivalTime);
        long hours = d.toHours();
        long minutes = d.toMinutesPart();
        return hours + "h " + minutes + "m";
    }

    public String getRoute() {
        return source + " -> " + destination;
    }

    public String getIataRoute() {
        String src = sourceAirportCode != null ? sourceAirportCode : source;
        String dst = destinationAirportCode != null ? destinationAirportCode : destination;
        return src + " → " + dst;
    }

    public String getFullRouteDisplay() {
        return getIataRoute() + " (" + source + " to " + destination + ")";
    }

    public String getAircraftModelDisplay() {
        return getAircraftModel();
    }

    public String getRescheduleDisplay() {
        return flightNumber + " (" + airline + " · " + getAircraftModel() + ") | " +
                getIataRoute() + " | Dep: " + getFormattedDeparture() + " | Arr: " + getFormattedArrival() +
                " | Available Seats: " + availableSeats + " | Fare: ₹" + price;
    }

    @Override
    public String toString() {
        return getRescheduleDisplay();
    }
}
