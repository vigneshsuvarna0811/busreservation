package com.busreservation.service;

import com.busreservation.exception.BusNotFoundException;
import com.busreservation.exception.InvalidBookingException;
import com.busreservation.exception.SeatNotAvailableException;
import com.busreservation.model.Booking;
import com.busreservation.model.Bus;
import com.busreservation.model.Passenger;

import java.sql.SQLException;

/**
 * Interface defining the contracts for seat reservation operations.
 */
public interface Reservable {

    /**
     * Reserves a seat on a bus for a passenger.
     * 
     * @param bus the Bus to reserve a seat on
     * @param passenger the Passenger details
     * @return the created Booking details
     * @throws SeatNotAvailableException if the chosen seat is already taken or no seats are available
     * @throws InvalidBookingException if validation of booking details fails
     * @throws SQLException if a database error occurs
     */
    Booking reserveSeat(Bus bus, Passenger passenger) 
            throws SeatNotAvailableException, InvalidBookingException, SQLException;

    /**
     * Cancels an existing reservation.
     * 
     * @param ticketId the ticket ID of the booking to cancel
     * @throws InvalidBookingException if the booking is already cancelled or validation fails
     * @throws BusNotFoundException if the associated bus is not found in database
     * @throws SQLException if a database error occurs
     */
    void cancelReservation(String ticketId) 
            throws InvalidBookingException, BusNotFoundException, SQLException;
}
