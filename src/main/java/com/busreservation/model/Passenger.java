package com.busreservation.model;

/**
 * Class representing a Passenger.
 * Extends Person to add seat number and ticket ID details.
 */
public class Passenger extends Person {
    private int seatNumber;
    private String ticketId;

    /**
     * Constructor with all fields.
     */
    public Passenger(String name, int age, String gender, String contactNumber, int seatNumber, String ticketId) {
        super(name, age, gender, contactNumber);
        this.seatNumber = seatNumber;
        this.ticketId = ticketId;
    }

    /**
     * Constructor without ticket ID (useful during registration before ID assignment).
     */
    public Passenger(String name, int age, String gender, String contactNumber, int seatNumber) {
        super(name, age, gender, contactNumber);
        this.seatNumber = seatNumber;
    }

    // Getters and Setters
    public int getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
    }

    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }
}
