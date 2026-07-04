package com.busreservation.exception;

/**
 * Exception thrown when booking details or parameters are invalid.
 */
public class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}
