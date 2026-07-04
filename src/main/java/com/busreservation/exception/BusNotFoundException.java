package com.busreservation.exception;

/**
 * Exception thrown when a requested bus is not found.
 */
public class BusNotFoundException extends Exception {
    public BusNotFoundException(String message) {
        super(message);
    }
}
