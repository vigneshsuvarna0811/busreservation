package com.busreservation;

import com.busreservation.service.ReservationService;
import com.busreservation.ui.MainDashboard;
import com.busreservation.util.DatabaseConnection;

import javax.swing.*;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Entry point of the Bus Ticket Reservation System.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Initialize core services
        ReservationService reservationService = new ReservationService();

        // 2. Perform background check on Database connection
        try {
            DatabaseConnection dbConn = DatabaseConnection.getInstance();
            try (Connection conn = dbConn.getConnection()) {
                System.out.println("Database connectivity verified successfully.");
            }
        } catch (SQLException e) {
            System.err.println("Database connection warning: " + e.getMessage());
            // Show warning dialog on startup but still let the application load
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(
                        null,
                        "Could not establish database connection on startup.\n" +
                        "Details: " + e.getMessage() + "\n\n" +
                        "Please ensure:\n" +
                        "1. MySQL is running.\n" +
                        "2. Database 'bus_reservation' exists and 'schema.sql' was executed.\n" +
                        "3. Connection credentials in 'src/main/resources/db.properties' are correct.\n\n" +
                        "The app will continue running but queries will fail.",
                        "Database Connection Warning",
                        JOptionPane.WARNING_MESSAGE
                );
            });
        }

        // 3. Launch Main Application on Swing EDT
        SwingUtilities.invokeLater(() -> {
            MainDashboard dashboard = new MainDashboard(reservationService);
            dashboard.setVisible(true);
        });
    }
}
