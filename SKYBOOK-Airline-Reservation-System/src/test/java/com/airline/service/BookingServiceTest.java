package com.airline.service;

import com.airline.model.Passenger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BookingServiceTest {

    private BookingService bookingService;

    @BeforeEach
    void setup() {
        bookingService = new BookingService();
    }

    @Test
    void testFareCalculation() {
        BigDecimal flightPrice = new BigDecimal("4500.50");

        assertEquals(new BigDecimal("4500.50"), bookingService.calculateFare(flightPrice, 1));
        assertEquals(new BigDecimal("9001.00"), bookingService.calculateFare(flightPrice, 2));
        assertEquals(new BigDecimal("18002.00"), bookingService.calculateFare(flightPrice, 4));
        assertEquals(BigDecimal.ZERO, bookingService.calculateFare(flightPrice, 0));
        assertEquals(BigDecimal.ZERO, bookingService.calculateFare(null, 3));
    }

    @Test
    void testValidationFailsForPastTravelDate() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        List<Passenger> passengers = List.of(new Passenger("John Doe", 30, null, null, null));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.bookFlight(1, 10, yesterday, passengers);
        });

        assertTrue(ex.getMessage().contains("past"), "Error message should mention that travel date cannot be in the past");
    }

    @Test
    void testValidationFailsForEmptyPassengers() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        assertThrows(IllegalArgumentException.class, () -> {
            bookingService.bookFlight(1, 10, tomorrow, Collections.emptyList());
        });
    }

    @Test
    void testValidationFailsForInvalidPassengerAge() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Passenger> invalidPassengers = List.of(new Passenger("Old One", 150, null, null, null));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.bookFlight(1, 10, tomorrow, invalidPassengers);
        });

        assertTrue(ex.getMessage().contains("age"));
    }

    @Test
    void testValidationFailsForEmptyPNR() {
        assertThrows(IllegalArgumentException.class, () -> {
            bookingService.getBookingByPNR("");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            bookingService.cancelBooking("   ");
        });
    }
}
