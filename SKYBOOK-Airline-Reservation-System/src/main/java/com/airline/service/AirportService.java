package com.airline.service;

import com.airline.dao.AirportDAO;
import com.airline.model.Airport;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer coordinating Airport registry business logic and validations.
 */
public class AirportService {

    private final AirportDAO airportDAO;

    public AirportService() {
        this.airportDAO = new AirportDAO();
    }

    public AirportService(AirportDAO airportDAO) {
        this.airportDAO = airportDAO;
    }

    public List<Airport> getAllAirports() throws SQLException {
        return airportDAO.getAllAirports();
    }

    public Airport getById(int id) throws SQLException {
        return airportDAO.getById(id);
    }

    public Airport getByCode(String code) throws SQLException {
        return airportDAO.getByCode(code);
    }

    public List<Airport> searchAirports(String query) throws SQLException {
        return airportDAO.searchAirports(query);
    }

    public void saveAirport(Airport airport) throws SQLException, IllegalArgumentException {
        validateAirport(airport);

        if (airport.getId() > 0) {
            airportDAO.updateAirport(airport);
        } else {
            Airport existing = airportDAO.getByCode(airport.getAirportCode());
            if (existing != null) {
                throw new IllegalArgumentException("Airport with IATA code '" + airport.getAirportCode() + "' already exists!");
            }
            airportDAO.createAirport(airport);
        }
    }

    public boolean deleteAirport(int id) throws SQLException {
        return airportDAO.deleteAirport(id);
    }

    /**
     * Validates that route origin and destination airports are valid and different.
     */
    public void validateRoute(String sourceCode, String destCode) throws IllegalArgumentException {
        if (sourceCode == null || sourceCode.isBlank()) {
            throw new IllegalArgumentException("Source airport is required.");
        }
        if (destCode == null || destCode.isBlank()) {
            throw new IllegalArgumentException("Destination airport is required.");
        }
        if (sourceCode.trim().equalsIgnoreCase(destCode.trim())) {
            throw new IllegalArgumentException("Source and Destination airports cannot be the same!");
        }
    }

    private void validateAirport(Airport airport) {
        if (airport == null) {
            throw new IllegalArgumentException("Airport cannot be null.");
        }
        if (airport.getAirportCode() == null || !airport.getAirportCode().trim().toUpperCase().matches("^[A-Z]{3}$")) {
            throw new IllegalArgumentException("Airport IATA code must be exactly 3 uppercase letters (e.g. DEL, BOM, HYD).");
        }
        if (airport.getAirportName() == null || airport.getAirportName().trim().isBlank()) {
            throw new IllegalArgumentException("Airport name is required.");
        }
        if (airport.getCity() == null || airport.getCity().trim().isBlank()) {
            throw new IllegalArgumentException("City name is required.");
        }
        if (airport.getCountry() == null || airport.getCountry().trim().isBlank()) {
            throw new IllegalArgumentException("Country is required.");
        }
    }
}

