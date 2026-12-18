-- ========================================================
-- Airline Reservation System - Seed / Sample Data
-- Database: MySQL 8.0+
-- ========================================================

USE airline_db;

-- 1. Sample Users
-- Password for 'admin': 'admin123'
-- Password for 'john_doe': 'customer123'
-- Salt used: 'd9f8e7c6b5a41320'
-- Password Hash = SHA256(password + salt)
-- SHA256('admin123d9f8e7c6b5a41320') = '581defa838f19c29f00020c1805c6f4d2d1b6531a0188e05daee78327bdaf3ea'
-- SHA256('customer123d9f8e7c6b5a41320') = '62410736e00b03f26a6a1526433c32425fb9386332577bb39c32111302111224'

INSERT INTO users (username, password_hash, salt, full_name, email, phone, role) VALUES
('admin', '581defa838f19c29f00020c1805c6f4d2d1b6531a0188e05daee78327bdaf3ea', 'd9f8e7c6b5a41320', 'System Administrator', 'admin@skywings.com', '+91-9876543210', 'ADMIN'),
('john_doe', '62410736e00b03f26a6a1526433c32425fb9386332577bb39c32111302111224', 'd9f8e7c6b5a41320', 'John Doe', 'john.doe@example.com', '+91-9123456789', 'CUSTOMER')
ON DUPLICATE KEY UPDATE password_hash=VALUES(password_hash);

-- 2. Sample Flights (Scheduled between prominent cities across dates)
INSERT INTO flights (flight_number, airline, source, destination, departure_time, arrival_time, price, total_seats, available_seats, status) VALUES
('AI-101', 'Air India', 'Delhi', 'Mumbai', '2026-11-25 06:00:00', '2026-11-25 08:15:00', 4500.00, 180, 175, 'SCHEDULED'),
('6E-204', 'IndiGo', 'Delhi', 'Mumbai', '2026-11-25 10:30:00', '2026-11-25 12:45:00', 3800.00, 180, 160, 'SCHEDULED'),
('UK-820', 'Vistara', 'Mumbai', 'Bangalore', '2026-11-25 16:00:00', '2026-11-25 17:45:00', 5200.00, 160, 150, 'SCHEDULED'),
('AI-405', 'Air India', 'Bangalore', 'Delhi', '2026-11-26 14:00:00', '2026-11-26 16:50:00', 5800.00, 180, 180, 'SCHEDULED'),
('SG-302', 'SpiceJet', 'Delhi', 'Goa', '2026-11-26 07:15:00', '2026-11-26 09:45:00', 4900.00, 189, 180, 'SCHEDULED'),
('6E-551', 'IndiGo', 'Kolkata', 'Chennai', '2026-11-27 08:30:00', '2026-11-27 10:50:00', 4200.00, 180, 178, 'SCHEDULED'),
('UK-932', 'Vistara', 'Delhi', 'Bangalore', '2026-11-27 17:00:00', '2026-11-27 19:40:00', 6100.00, 160, 155, 'SCHEDULED'),
('AI-602', 'Air India', 'Mumbai', 'Kolkata', '2026-11-28 11:30:00', '2026-11-28 14:10:00', 5500.00, 180, 180, 'SCHEDULED')
ON DUPLICATE KEY UPDATE flight_number=flight_number;

-- 3. Sample Bookings and Passengers for Demo Lookup
INSERT INTO bookings (id, pnr, user_id, flight_id, travel_date, total_passengers, total_amount, status) VALUES
(1, 'SW8492', 2, 1, '2026-11-05', 2, 9000.00, 'CONFIRMED')
ON DUPLICATE KEY UPDATE id=id;

INSERT INTO passengers (id, booking_id, name, age, gender, seat_number, id_proof) VALUES
(1, 1, 'John Doe', 32, 'MALE', '12A', 'PASSPORT-A9876543'),
(2, 1, 'Jane Doe', 29, 'FEMALE', '12B', 'PASSPORT-A9876544')
ON DUPLICATE KEY UPDATE id=id;
