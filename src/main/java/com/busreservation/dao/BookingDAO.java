package com.busreservation.dao;

import com.busreservation.model.Booking;
import com.busreservation.model.Bus;
import com.busreservation.model.Passenger;
import com.busreservation.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for Booking entity.
 * Handles database operations for bookings.
 */
public class BookingDAO {
    private final BusDAO busDAO = new BusDAO();

    /**
     * Checks if a specific seat is already booked and active on a bus.
     * 
     * @param busId the ID of the bus
     * @param seatNumber the seat number to check
     * @return true if the seat is booked, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean isSeatBooked(int busId, int seatNumber) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bookings WHERE bus_id = ? AND seat_number = ? AND status = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, busId);
            stmt.setInt(2, seatNumber);
            stmt.setString(3, Booking.Status.BOOKED.name());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /**
     * Saves a new booking to the database.
     * Receives a Connection to participate in transactions.
     * 
     * @param conn the active transaction connection
     * @param booking the Booking object to save
     * @throws SQLException if a database error occurs
     */
    public void saveBooking(Connection conn, Booking booking) throws SQLException {
        String sql = "INSERT INTO bookings (ticket_id, bus_id, passenger_name, age, gender, contact, seat_number, booking_date, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            Passenger passenger = booking.getPassenger();
            stmt.setString(1, booking.getTicketId());
            stmt.setInt(2, booking.getBus().getBusId());
            stmt.setString(3, passenger.getName());
            stmt.setInt(4, passenger.getAge());
            stmt.setString(5, passenger.getGender());
            stmt.setString(6, passenger.getContactNumber());
            stmt.setInt(7, passenger.getSeatNumber());
            stmt.setDate(8, java.sql.Date.valueOf(booking.getBookingDate()));
            stmt.setString(9, booking.getStatus().name());
            stmt.executeUpdate();
        }
    }

    /**
     * Updates the status of a booking (e.g., to CANCELLED).
     * Receives a Connection to participate in transactions.
     * 
     * @param conn the active transaction connection
     * @param ticketId the ticket ID of the booking
     * @param status the new status
     * @throws SQLException if a database error occurs
     */
    public void updateBookingStatus(Connection conn, String ticketId, String status) throws SQLException {
        String sql = "UPDATE bookings SET status = ? WHERE ticket_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setString(2, ticketId);
            stmt.executeUpdate();
        }
    }

    /**
     * Retrieves a booking by its ticket ID.
     * 
     * @param ticketId the ticket ID of the booking
     * @return Booking object or null if not found
     * @throws SQLException if a database error occurs
     */
    public Booking getBookingById(String ticketId) throws SQLException {
        String sql = "SELECT * FROM bookings WHERE ticket_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ticketId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractBookingFromResultSet(rs);
                }
            }
        }
        return null;
    }

    /**
     * Retrieves all bookings associated with a passenger's name (case-insensitive search).
     * 
     * @param passengerName the name of the passenger
     * @return List of Booking objects matching the search criteria
     * @throws SQLException if a database error occurs
     */
    public List<Booking> getBookingsByPassengerName(String passengerName) throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE LOWER(passenger_name) LIKE LOWER(?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + passengerName + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(extractBookingFromResultSet(rs));
                }
            }
        }
        return bookings;
    }

    /**
     * Helper method to map a ResultSet row to a Booking object.
     */
    private Booking extractBookingFromResultSet(ResultSet rs) throws SQLException {
        int busId = rs.getInt("bus_id");
        Bus bus = busDAO.getBusById(busId);

        String ticketId = rs.getString("ticket_id");
        String passengerName = rs.getString("passenger_name");
        int age = rs.getInt("age");
        String gender = rs.getString("gender");
        String contact = rs.getString("contact");
        int seatNumber = rs.getInt("seat_number");

        Passenger passenger = new Passenger(passengerName, age, gender, contact, seatNumber, ticketId);
        LocalDate bookingDate = rs.getDate("booking_date").toLocalDate();
        Booking.Status status = Booking.Status.valueOf(rs.getString("status"));

        return new Booking(ticketId, passenger, bus, bookingDate, status);
    }
}
