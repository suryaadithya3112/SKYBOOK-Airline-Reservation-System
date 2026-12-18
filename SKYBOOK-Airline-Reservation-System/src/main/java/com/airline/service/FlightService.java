package com.airline.service;

import com.airline.dao.FlightDAO;
import com.airline.model.Flight;
import com.airline.model.FlightFilterCriteria;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Service managing flight catalog, advanced search filters, and scheduling.
 */
public class FlightService {

    private final FlightDAO flightDAO;

    public FlightService() {
        this.flightDAO = new FlightDAO();
    }

    public FlightService(FlightDAO flightDAO) {
        this.flightDAO = flightDAO;
    }

    public List<Flight> searchFlights(String source, String destination, LocalDate travelDate) throws SQLException {
        return flightDAO.searchFlights(source, destination, travelDate);
    }

    public List<Flight> searchFlightsAdvanced(FlightFilterCriteria criteria) throws SQLException {
        return flightDAO.searchFlightsAdvanced(criteria);
    }

    public List<Flight> getAllScheduledFlightsWithDetails() throws SQLException {
        return flightDAO.getAllScheduledFlightsWithDetails();
    }

    public List<Flight> getAlternativeFlightsForReschedule(int currentFlightId, int requiredSeats) throws SQLException {
        Flight currentFlight = flightDAO.getById(currentFlightId);
        if (currentFlight == null) {
            throw new IllegalArgumentException("Original flight not found.");
        }
        return flightDAO.getAlternativeFlightsForReschedule(
                currentFlight.getId(),
                currentFlight.getSource(),
                currentFlight.getDestination(),
                currentFlight.getSourceAirportCode(),
                currentFlight.getDestinationAirportCode(),
                requiredSeats
        );
    }

    public List<String> getDistinctAirlines() throws SQLException {
        return flightDAO.getDistinctAirlines();
    }

    public List<Flight> getAllFlights() throws SQLException {
        return flightDAO.getAllFlights();
    }

    public Flight getFlightById(int id) throws SQLException {
        return flightDAO.getById(id);
    }

    public void addFlight(Flight flight) throws SQLException, IllegalArgumentException {
        validateFlight(flight);
        if (flight.getAvailableSeats() <= 0) {
            flight.setAvailableSeats(flight.getTotalSeats());
        }
        boolean success = flightDAO.addFlight(flight);
        if (!success) {
            throw new SQLException("Failed to add new flight schedule.");
        }
    }

    public void updateFlight(Flight flight) throws SQLException, IllegalArgumentException {
        if (flight.getId() <= 0) {
            throw new IllegalArgumentException("Invalid flight ID for update.");
        }
        validateFlight(flight);
        boolean success = flightDAO.updateFlight(flight);
        if (!success) {
            throw new SQLException("Flight update failed or flight not found.");
        }
    }

    public void deleteFlight(int flightId) throws SQLException, IllegalArgumentException {
        if (flightId <= 0) {
            throw new IllegalArgumentException("Invalid flight ID for deletion.");
        }
        boolean success = flightDAO.deleteFlight(flightId);
        if (!success) {
            throw new SQLException("Could not delete flight (it may have active bookings).");
        }
    }

    public List<String> getSources() throws SQLException {
        return flightDAO.getDistinctSources();
    }

    public List<String> getDestinations() throws SQLException {
        return flightDAO.getDistinctDestinations();
    }

    private void validateFlight(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Flight data cannot be null.");
        }
        if (flight.getFlightNumber() == null || flight.getFlightNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Flight number is required (e.g., AI-202).");
        }
        if (flight.getAirline() == null || flight.getAirline().trim().isEmpty()) {
            throw new IllegalArgumentException("Airline name is required.");
        }
        if (flight.getSource() == null || flight.getSource().trim().isEmpty()) {
            throw new IllegalArgumentException("Departure source city is required.");
        }
        if (flight.getDestination() == null || flight.getDestination().trim().isEmpty()) {
            throw new IllegalArgumentException("Destination city is required.");
        }
        if (flight.getSource().trim().equalsIgnoreCase(flight.getDestination().trim())) {
            throw new IllegalArgumentException("Source and Destination cities cannot be the same.");
        }
        if (flight.getDepartureTime() == null || flight.getArrivalTime() == null) {
            throw new IllegalArgumentException("Departure and Arrival timestamps are required.");
        }
        if (!flight.getDepartureTime().isBefore(flight.getArrivalTime())) {
            throw new IllegalArgumentException("Departure time must be strictly before arrival time.");
        }
        if (flight.getPrice() == null || flight.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Flight fare must be greater than zero.");
        }
        if (flight.getTotalSeats() <= 0) {
            throw new IllegalArgumentException("Total seat capacity must be at least 1.");
        }
    }
}
