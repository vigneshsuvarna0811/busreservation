package com.busreservation.service;

import com.busreservation.dao.BookingDAO;
import com.busreservation.dao.BusDAO;
import com.busreservation.exception.BusNotFoundException;
import com.busreservation.exception.InvalidBookingException;
import com.busreservation.exception.SeatNotAvailableException;
import com.busreservation.model.Booking;
import com.busreservation.model.Bus;
import com.busreservation.model.Passenger;
import com.busreservation.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Service implementation managing reservations.
 * Coordinates input validations, DAO lookups, and transaction operations.
 */
public class ReservationService implements Reservable {
    private final BusDAO busDAO = new BusDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    @Override
    public Booking reserveSeat(Bus bus, Passenger passenger) 
            throws SeatNotAvailableException, InvalidBookingException, SQLException {
        
        // 1. Validation of inputs
        if (passenger.getName() == null || passenger.getName().trim().isEmpty()) {
            throw new InvalidBookingException("Passenger name cannot be empty.");
        }
        if (passenger.getAge() <= 0) {
            throw new InvalidBookingException("Passenger age must be a positive integer.");
        }
        if (passenger.getContactNumber() == null || passenger.getContactNumber().trim().isEmpty()) {
            throw new InvalidBookingException("Passenger contact number cannot be empty.");
        }
        if (passenger.getSeatNumber() <= 0 || passenger.getSeatNumber() > bus.getTotalSeats()) {
            throw new InvalidBookingException("Seat number " + passenger.getSeatNumber() + 
                    " is out of range. Bus has seats from 1 to " + bus.getTotalSeats() + ".");
        }

        // 2. Business check: Seat availability
        if (bus.getAvailableSeats() <= 0) {
            throw new SeatNotAvailableException("No seats available on this bus.");
        }
        if (bookingDAO.isSeatBooked(bus.getBusId(), passenger.getSeatNumber())) {
            throw new SeatNotAvailableException("Seat number " + passenger.getSeatNumber() + 
                    " is already reserved for this bus.");
        }

        // 3. Generate unique Ticket ID
        String ticketId = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        passenger.setTicketId(ticketId);

        // 4. Create booking
        Booking booking = new Booking(ticketId, passenger, bus, LocalDate.now(), Booking.Status.BOOKED);

        // 5. Transaction logic
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false); // Begin transaction

            // Save booking in db
            bookingDAO.saveBooking(conn, booking);

            // Update available seats: decrement by 1
            busDAO.updateAvailableSeats(conn, bus.getBusId(), -1);

            conn.commit(); // Commit transaction
            
            // Update the local bus model seat count as well
            bus.setAvailableSeats(bus.getAvailableSeats() - 1);
            
            return booking;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback if error occurs
                } catch (SQLException ex) {
                    System.err.println("Rollback failed: " + ex.getMessage());
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    System.err.println("Connection close failed: " + ex.getMessage());
                }
            }
        }
    }

    @Override
    public void cancelReservation(String ticketId) 
            throws InvalidBookingException, BusNotFoundException, SQLException {
        
        if (ticketId == null || ticketId.trim().isEmpty()) {
            throw new InvalidBookingException("Ticket ID cannot be empty.");
        }

        // 1. Fetch booking details
        Booking booking = bookingDAO.getBookingById(ticketId);
        if (booking == null) {
            throw new InvalidBookingException("No booking found with Ticket ID: " + ticketId);
        }

        // 2. Check if already cancelled
        if (booking.getStatus() == Booking.Status.CANCELLED) {
            throw new InvalidBookingException("This reservation has already been cancelled.");
        }

        // 3. Verify bus exists
        Bus bus = busDAO.getBusById(booking.getBus().getBusId());
        if (bus == null) {
            throw new BusNotFoundException("The associated bus ID " + booking.getBus().getBusId() + " was not found.");
        }

        // 4. Transaction logic
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false); // Begin transaction

            // Update booking status
            bookingDAO.updateBookingStatus(conn, ticketId, Booking.Status.CANCELLED.name());

            // Restore seat: increment available seats by 1
            busDAO.updateAvailableSeats(conn, bus.getBusId(), 1);

            conn.commit(); // Commit transaction
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Rollback failed: " + ex.getMessage());
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    System.err.println("Connection close failed: " + ex.getMessage());
                }
            }
        }
    }

    // Delegate methods to expose DAO queries to the Presentation (UI) layer

    /**
     * Retrieve all buses.
     */
    public List<Bus> getAllBuses() throws SQLException {
        return busDAO.getAllBuses();
    }

    /**
     * Search booking by ticket ID.
     */
    public Booking getBookingById(String ticketId) throws SQLException {
        if (ticketId == null || ticketId.trim().isEmpty()) {
            return null;
        }
        return bookingDAO.getBookingById(ticketId.trim());
    }

    /**
     * Search bookings by passenger name.
     */
    public List<Booking> getBookingsByPassengerName(String passengerName) throws SQLException {
        if (passengerName == null || passengerName.trim().isEmpty()) {
            return List.of();
        }
        return bookingDAO.getBookingsByPassengerName(passengerName.trim());
    }
}
