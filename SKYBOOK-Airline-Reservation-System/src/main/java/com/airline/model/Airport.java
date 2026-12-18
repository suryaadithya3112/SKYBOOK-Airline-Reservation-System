package com.airline.model;

import java.time.LocalDateTime;

/**
 * Airport entity representing an airport with official IATA 3-letter code.
 */
public class Airport {
    private int id;
    private String airportCode;
    private String airportName;
    private String city;
    private String country;
    private String terminalInformation;
    private LocalDateTime createdAt;

    public Airport() {
    }

    public Airport(int id, String airportCode, String airportName, String city, String country,
                   String terminalInformation, LocalDateTime createdAt) {
        this.id = id;
        this.airportCode = airportCode;
        this.airportName = airportName;
        this.city = city;
        this.country = country;
        this.terminalInformation = terminalInformation;
        this.createdAt = createdAt;
    }

    public Airport(String airportCode, String airportName, String city, String country, String terminalInformation) {
        this.airportCode = airportCode;
        this.airportName = airportName;
        this.city = city;
        this.country = country;
        this.terminalInformation = terminalInformation;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAirportCode() {
        return airportCode != null ? airportCode.toUpperCase() : null;
    }

    public void setAirportCode(String airportCode) {
        this.airportCode = airportCode != null ? airportCode.toUpperCase().trim() : null;
    }

    public String getAirportName() {
        return airportName;
    }

    public void setAirportName(String airportName) {
        this.airportName = airportName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getTerminalInformation() {
        return terminalInformation;
    }

    public void setTerminalInformation(String terminalInformation) {
        this.terminalInformation = terminalInformation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Format for searchable dropdowns: "DEL - Indira Gandhi Intl (Delhi, India)"
     */
    public String getDisplayName() {
        return (airportCode != null ? airportCode : "---") + " – " + city + " (" + airportName + ")";
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}

