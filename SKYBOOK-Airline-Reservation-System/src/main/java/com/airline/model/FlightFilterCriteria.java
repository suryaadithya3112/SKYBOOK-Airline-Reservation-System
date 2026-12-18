package com.airline.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Filter criteria model for multi-faceted flight search in SKYBOOK V2.0.
 */
public class FlightFilterCriteria {
    private String source;
    private String destination;
    private LocalDate travelDate;
    private String airline;
    private String manufacturer; // 'Airbus', 'Boeing', or null
    private String aircraftModel;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Integer minAvailableSeats;
    private String timeSlot; // 'ANY', 'MORNING' (06-12), 'AFTERNOON' (12-18), 'EVENING' (18-24), 'NIGHT' (00-06)

    public FlightFilterCriteria() {
    }

    public FlightFilterCriteria(String source, String destination, LocalDate travelDate) {
        this.source = source;
        this.destination = destination;
        this.travelDate = travelDate;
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

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public void setTravelDate(LocalDate travelDate) {
        this.travelDate = travelDate;
    }

    public String getAirline() {
        return airline;
    }

    public void setAirline(String airline) {
        this.airline = airline;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getAircraftModel() {
        return aircraftModel;
    }

    public void setAircraftModel(String aircraftModel) {
        this.aircraftModel = aircraftModel;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public Integer getMinAvailableSeats() {
        return minAvailableSeats;
    }

    public void setMinAvailableSeats(Integer minAvailableSeats) {
        this.minAvailableSeats = minAvailableSeats;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }
}

