package com.airline.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Report model aggregating revenue and reservation statistics.
 */
public class RevenueReport {
    private BigDecimal totalRevenue;
    private int totalBookings;
    private int confirmedBookings;
    private int cancelledBookings;
    private int totalPassengers;
    private List<FlightRevenueItem> flightBreakdown = new ArrayList<>();

    public RevenueReport() {
        this.totalRevenue = BigDecimal.ZERO;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public int getTotalBookings() {
        return totalBookings;
    }

    public void setTotalBookings(int totalBookings) {
        this.totalBookings = totalBookings;
    }

    public int getConfirmedBookings() {
        return confirmedBookings;
    }

    public void setConfirmedBookings(int confirmedBookings) {
        this.confirmedBookings = confirmedBookings;
    }

    public int getCancelledBookings() {
        return cancelledBookings;
    }

    public void setCancelledBookings(int cancelledBookings) {
        this.cancelledBookings = cancelledBookings;
    }

    public int getTotalPassengers() {
        return totalPassengers;
    }

    public void setTotalPassengers(int totalPassengers) {
        this.totalPassengers = totalPassengers;
    }

    public List<FlightRevenueItem> getFlightBreakdown() {
        return flightBreakdown;
    }

    public void setFlightBreakdown(List<FlightRevenueItem> flightBreakdown) {
        this.flightBreakdown = flightBreakdown;
    }

    /**
     * Item row for breakdown table per flight.
     */
    public static class FlightRevenueItem {
        private String flightNumber;
        private String airline;
        private String route;
        private int bookingsCount;
        private int passengersCount;
        private BigDecimal revenue;

        public FlightRevenueItem(String flightNumber, String airline, String route,
                                 int bookingsCount, int passengersCount, BigDecimal revenue) {
            this.flightNumber = flightNumber;
            this.airline = airline;
            this.route = route;
            this.bookingsCount = bookingsCount;
            this.passengersCount = passengersCount;
            this.revenue = revenue;
        }

        public String getFlightNumber() {
            return flightNumber;
        }

        public String getAirline() {
            return airline;
        }

        public String getRoute() {
            return route;
        }

        public int getBookingsCount() {
            return bookingsCount;
        }

        public int getPassengersCount() {
            return passengersCount;
        }

        public BigDecimal getRevenue() {
            return revenue;
        }
    }
}
