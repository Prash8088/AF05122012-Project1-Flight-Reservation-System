-- ============================================
-- Flight Reservation System - Database Schema
-- ============================================

CREATE DATABASE IF NOT EXISTS flight_reservation_db;
USE flight_reservation_db;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(15),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Flights Table
CREATE TABLE IF NOT EXISTS flights (
    flight_id INT AUTO_INCREMENT PRIMARY KEY,
    flight_number VARCHAR(20) UNIQUE NOT NULL,
    airline VARCHAR(100) NOT NULL,
    source VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    departure_time DATETIME NOT NULL,
    arrival_time DATETIME NOT NULL,
    total_seats INT NOT NULL,
    seats_available INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    flight_class ENUM('Economy', 'Business', 'First') DEFAULT 'Economy',
    status ENUM('Scheduled', 'Delayed', 'Cancelled') DEFAULT 'Scheduled'
);

-- Bookings Table
CREATE TABLE IF NOT EXISTS bookings (
    booking_id VARCHAR(20) PRIMARY KEY,
    user_id INT NOT NULL,
    flight_id INT NOT NULL,
    passenger_name VARCHAR(100) NOT NULL,
    seat_no VARCHAR(10) NOT NULL,
    flight_class ENUM('Economy', 'Business', 'First') NOT NULL,
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('Confirmed', 'Cancelled') DEFAULT 'Confirmed',
    amount_paid DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (flight_id) REFERENCES flights(flight_id) ON DELETE CASCADE
);

-- ============================================
-- Sample Data
-- ============================================

-- Admin user (password: admin123)
INSERT INTO users (name, email, password, phone) VALUES
('Admin', 'admin@flightreserve.com', 'admin123', '9999999999');

-- Sample Flights
INSERT INTO flights (flight_number, airline, source, destination, departure_time, arrival_time, total_seats, seats_available, price, flight_class) VALUES
('AI-101', 'Air India', 'Mumbai', 'Delhi', '2026-05-01 06:00:00', '2026-05-01 08:15:00', 180, 180, 4500.00, 'Economy'),
('AI-102', 'Air India', 'Delhi', 'Mumbai', '2026-05-01 10:00:00', '2026-05-01 12:15:00', 180, 180, 4500.00, 'Economy'),
('6E-201', 'IndiGo', 'Bangalore', 'Chennai', '2026-05-01 07:30:00', '2026-05-01 08:45:00', 200, 200, 2800.00, 'Economy'),
('6E-202', 'IndiGo', 'Chennai', 'Bangalore', '2026-05-01 13:00:00', '2026-05-01 14:15:00', 200, 200, 2800.00, 'Economy'),
('SG-301', 'SpiceJet', 'Hyderabad', 'Kolkata', '2026-05-02 09:00:00', '2026-05-02 11:30:00', 150, 150, 5200.00, 'Economy'),
('UK-401', 'Vistara', 'Mumbai', 'Bangalore', '2026-05-02 14:00:00', '2026-05-02 15:45:00', 120, 120, 6800.00, 'Business'),
('AI-501', 'Air India', 'Delhi', 'Kolkata', '2026-05-03 08:00:00', '2026-05-03 10:30:00', 180, 180, 5500.00, 'Economy'),
('6E-601', 'IndiGo', 'Pune', 'Delhi', '2026-05-03 11:00:00', '2026-05-03 13:30:00', 200, 200, 4200.00, 'Economy');
