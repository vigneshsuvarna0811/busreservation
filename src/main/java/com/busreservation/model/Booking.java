package com.busreservation.model;

import java.time.LocalDate;

/**
 * Class representing a Booking.
 * Aggregates Passenger and Bus details to represent a complete reservation.
 */
public class Booking {
    
    /**
     * Enum for the status of the booking.
     */
    public enum Status {
        BOOKED,
        CANCELLED
    }

    private String ticketId;
    private Passenger passenger;
    private Bus bus;
    private LocalDate bookingDate;
    private Status status;

    /**
     * Parameterized constructor.
     */
    public Booking(String ticketId, Passenger passenger, Bus bus, LocalDate bookingDate, Status status) {
        this.ticketId = ticketId;
        this.passenger = passenger;
        this.bus = bus;
        this.bookingDate = bookingDate;
        this.status = status;
    }

    // Getters and Setters
    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public void setPassenger(Passenger passenger) {
        this.passenger = passenger;
    }

    public Bus getBus() {
        return bus;
    }

    public void setBus(Bus bus) {
        this.bus = bus;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
