package com.airline.model;

/**
 * Individual passenger attached to a booking.
 */
public class Passenger {
    private int id;
    private int bookingId;
    private String name;
    private int age;
    private Gender gender;
    private String seatNumber;
    private String idProof;

    public Passenger() {
    }

    public Passenger(int id, int bookingId, String name, int age, Gender gender, String seatNumber, String idProof) {
        this.id = id;
        this.bookingId = bookingId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.seatNumber = seatNumber;
        this.idProof = idProof;
    }

    public Passenger(String name, int age, Gender gender, String seatNumber, String idProof) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.seatNumber = seatNumber;
        this.idProof = idProof;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public String getIdProof() {
        return idProof;
    }

    public void setIdProof(String idProof) {
        this.idProof = idProof;
    }

    @Override
    public String toString() {
        return name + " (" + age + ", " + gender + ") - Seat: " + (seatNumber != null ? seatNumber : "Auto");
    }
}
