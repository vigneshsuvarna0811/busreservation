package com.busreservation.dao;

import com.busreservation.model.Bus;
import com.busreservation.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for Bus entity.
 * Handles database operations for buses.
 */
public class BusDAO {

    /**
     * Retrieves all available buses from the database.
     * 
     * @return List of Bus objects
     * @throws SQLException if a database access error occurs
     */
    public List<Bus> getAllBuses() throws SQLException {
        List<Bus> buses = new ArrayList<>();
        String sql = "SELECT * FROM buses";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                buses.add(extractBusFromResultSet(rs));
            }
        }
        return buses;
    }

    /**
     * Retrieves a specific bus by its ID.
     * 
     * @param busId the ID of the bus to retrieve
     * @return Bus object or null if not found
     * @throws SQLException if a database access error occurs
     */
    public Bus getBusById(int busId) throws SQLException {
        String sql = "SELECT * FROM buses WHERE bus_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, busId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractBusFromResultSet(rs);
                }
            }
        }
        return null;
    }

    /**
     * Updates the available seats count for a bus.
     * This version receives a Connection to participate in transactions.
     * 
     * @param conn the active transaction database connection
     * @param busId the ID of the bus
     * @param change the seat count change (negative for reserving, positive for cancellation)
     * @throws SQLException if a database error occurs
     */
    public void updateAvailableSeats(Connection conn, int busId, int change) throws SQLException {
        String sql = "UPDATE buses SET available_seats = available_seats + ? WHERE bus_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, change);
            stmt.setInt(2, busId);
            stmt.executeUpdate();
        }
    }

    /**
     * Helper method to map a ResultSet row to a Bus object.
     */
    private Bus extractBusFromResultSet(ResultSet rs) throws SQLException {
        return new Bus(
            rs.getInt("bus_id"),
            rs.getString("bus_number"),
            rs.getString("source"),
            rs.getString("destination"),
            rs.getString("departure_time"),
            rs.getString("arrival_time"),
            rs.getInt("total_seats"),
            rs.getInt("available_seats"),
            rs.getDouble("fare")
        );
    }
}
