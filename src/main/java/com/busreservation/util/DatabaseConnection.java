package com.busreservation.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton class to manage the JDBC database connection.
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private String url;
    private String username;
    private String password;

    /**
     * Private constructor to prevent instantiation.
     * Loads database credentials from db.properties.
     */
    private DatabaseConnection() {
        Properties properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                properties.load(input);
                this.url = properties.getProperty("db.url");
                this.username = properties.getProperty("db.username");
                this.password = properties.getProperty("db.password");
            } else {
                System.err.println("Warning: db.properties not found in resources. Using default parameters.");
                useDefaults();
            }
        } catch (Exception e) {
            System.err.println("Error reading db.properties: " + e.getMessage() + ". Using default parameters.");
            useDefaults();
        }

        // Register MySQL JDBC driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
        }
    }

    private void useDefaults() {
        this.url = "jdbc:mysql://localhost:3306/bus_reservation?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        this.username = "root";
        this.password = "password";
    }

    /**
     * Get the singleton instance of DatabaseConnection.
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Establish and return a connection to the database.
     * 
     * @return Connection object
     * @throws SQLException if database connection fails
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
