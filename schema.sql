-- Create the database if it doesn't exist
CREATE DATABASE IF NOT EXISTS bus_reservation;
USE bus_reservation;

-- Drop tables if they exist (to clean/re-run the script)
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS buses;

-- Create buses table
CREATE TABLE buses (
    bus_id INT AUTO_INCREMENT PRIMARY KEY,
    bus_number VARCHAR(50) NOT NULL UNIQUE,
    source VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    departure_time VARCHAR(50) NOT NULL, -- Stored as text (e.g., "08:00 AM" or "14:30") for simplicity in UI
    arrival_time VARCHAR(50) NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL,
    fare DECIMAL(10, 2) NOT NULL
);

-- Create bookings table
CREATE TABLE bookings (
    ticket_id VARCHAR(50) PRIMARY KEY,
    bus_id INT NOT NULL,
    passenger_name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(10) NOT NULL,
    contact VARCHAR(15) NOT NULL,
    seat_number INT NOT NULL,
    booking_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL, -- 'BOOKED' or 'CANCELLED'
    FOREIGN KEY (bus_id) REFERENCES buses(bus_id) ON DELETE CASCADE,
    UNIQUE (bus_id, seat_number, status) -- Prevents double booking of the same active seat
);

-- Seed sample data for 5 buses
INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare)
VALUES 
('BUS-A101', 'New York', 'Boston', '08:00 AM', '12:30 PM', 40, 40, 35.50),
('BUS-B202', 'Los Angeles', 'San Francisco', '09:30 AM', '04:00 PM', 30, 30, 45.00),
('BUS-C303', 'Chicago', 'Detroit', '01:00 PM', '06:00 PM', 35, 35, 28.00),
('BUS-D404', 'Houston', 'Dallas', '03:15 PM', '07:45 PM', 45, 45, 22.50),
('BUS-E505', 'Seattle', 'Portland', '06:00 PM', '09:15 PM', 25, 25, 18.75);
