package com.busreservation.exception;

/**
 * Exception thrown when a seat is already reserved and cannot be booked.
 */
public class SeatNotAvailableException extends Exception {
    public SeatNotAvailableException(String message) {
        super(message);
    }
}
