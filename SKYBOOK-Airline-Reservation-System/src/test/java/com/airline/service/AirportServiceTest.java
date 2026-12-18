package com.airline.service;

import com.airline.model.Airport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AirportServiceTest {

    private AirportService airportService;

    @BeforeEach
    void setup() {
        airportService = new AirportService();
    }

    @Test
    @DisplayName("Reject invalid airport codes: must be exactly three uppercase letters")
    void testAirportCodeValidation() {
        // Invalid lengths or characters
        assertThrows(IllegalArgumentException.class, () ->
                airportService.saveAirport(new Airport("DE", "Delhi Intl", "Delhi", "India", "T3")));

        assertThrows(IllegalArgumentException.class, () ->
                airportService.saveAirport(new Airport("DELH", "Delhi Intl", "Delhi", "India", "T3")));

        assertThrows(IllegalArgumentException.class, () ->
                airportService.saveAirport(new Airport("123", "Numeric Airport", "Delhi", "India", "T3")));

        assertThrows(IllegalArgumentException.class, () ->
                airportService.saveAirport(new Airport("D1L", "Alphanumeric Airport", "Delhi", "India", "T3")));
    }

    @Test
    @DisplayName("Route validation: source and destination cannot be identical")
    void testRouteValidation() {
        assertThrows(IllegalArgumentException.class, () ->
                airportService.validateRoute("DEL", "DEL"));

        assertThrows(IllegalArgumentException.class, () ->
                airportService.validateRoute("BOM", "bom"));

        assertDoesNotThrow(() ->
                airportService.validateRoute("DEL", "BOM"));
    }
}

