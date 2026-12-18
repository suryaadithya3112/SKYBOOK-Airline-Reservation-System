-- ========================================================
-- SkyWings to SKYBOOK Version 2.0 - Seed Data Migration
-- Pre-populates Aircraft Models, Airports, Coupons, and updates Flights
-- ========================================================

USE airline_db;

-- 1. Seed Aircraft Models (Airbus and Boeing fleet)
INSERT INTO aircraft_models (model_name, manufacturer, default_capacity) VALUES
('Airbus A319', 'Airbus', 140),
('Airbus A320', 'Airbus', 180),
('Airbus A320neo', 'Airbus', 186),
('Airbus A321', 'Airbus', 220),
('Airbus A321neo', 'Airbus', 232),
('Airbus A330', 'Airbus', 290),
('Airbus A350', 'Airbus', 325),
('Airbus A380', 'Airbus', 555),
('Boeing 737-800', 'Boeing', 189),
('Boeing 737 MAX 8', 'Boeing', 189),
('Boeing 747-8', 'Boeing', 410),
('Boeing 777-300ER', 'Boeing', 396),
('Boeing 787-8', 'Boeing', 242),
('Boeing 787-9', 'Boeing', 290),
('Boeing 787-10', 'Boeing', 330)
ON DUPLICATE KEY UPDATE default_capacity = VALUES(default_capacity);

-- 2. Seed Official IATA Airports
INSERT INTO airports (airport_code, airport_name, city, country, terminal_information) VALUES
('HYD', 'Rajiv Gandhi International Airport', 'Hyderabad', 'India', 'Terminal 1'),
('VGA', 'Vijayawada International Airport', 'Vijayawada', 'India', 'Terminal 1'),
('VTZ', 'Visakhapatnam International Airport', 'Visakhapatnam', 'India', 'Terminal 1'),
('BLR', 'Kempegowda International Airport', 'Bengaluru', 'India', 'Terminal 1 & 2'),
('MAA', 'Chennai International Airport', 'Chennai', 'India', 'Terminal 1 (Dom) & T2 (Intl)'),
('DEL', 'Indira Gandhi International Airport', 'Delhi', 'India', 'Terminal 2 & 3'),
('BOM', 'Chhatrapati Shivaji Maharaj International Airport', 'Mumbai', 'India', 'Terminal 1 & 2'),
('CCU', 'Netaji Subhash Chandra Bose International Airport', 'Kolkata', 'India', 'Terminal 2'),
('COK', 'Cochin International Airport', 'Kochi', 'India', 'Terminal 1 & 3'),
('GOI', 'Dabolim Airport / Manohar International', 'Goa', 'India', 'Terminal 1'),
('DXB', 'Dubai International Airport', 'Dubai', 'United Arab Emirates', 'Terminal 1 & 3'),
('SIN', 'Singapore Changi Airport', 'Singapore', 'Singapore', 'Terminal 1, 2, 3 & 4'),
('LHR', 'Heathrow Airport', 'London', 'United Kingdom', 'Terminal 2, 3, 4 & 5'),
('JFK', 'John F. Kennedy International Airport', 'New York', 'United States', 'Terminal 1, 4, 7 & 8'),
('KUP', 'Kuppam Airport', 'Kuppam', 'India', 'Terminal 1')
ON DUPLICATE KEY UPDATE airport_name = VALUES(airport_name), city = VALUES(city);

-- 3. Seed Promotional Coupons
INSERT INTO coupons (coupon_code, description, discount_type, discount_value, maximum_discount, minimum_booking_amount, valid_from, valid_until, usage_limit, used_count, active_status) VALUES
('WELCOME10', '10% discount for new customers (Max ₹1,000)', 'PERCENTAGE', 10.00, 1000.00, 0.00, '2026-01-01', '2028-12-31', 5000, 0, TRUE),
('FLY500', 'Flat ₹500 discount on bookings over ₹3,000', 'FLAT', 500.00, 500.00, 3000.00, '2026-01-01', '2028-12-31', 2000, 0, TRUE),
('AIRLINE15', '15% discount on domestic flights (Max ₹2,000)', 'PERCENTAGE', 15.00, 2000.00, 4000.00, '2026-01-01', '2028-12-31', 3000, 0, TRUE),
('STUDENT20', '20% special education discount (Max ₹2,500)', 'PERCENTAGE', 20.00, 2500.00, 2000.00, '2026-01-01', '2028-12-31', 1500, 0, TRUE),
('TRAVEL1000', 'Flat ₹1,000 discount on premium routes over ₹8,000', 'FLAT', 1000.00, 1000.00, 8000.00, '2026-01-01', '2028-12-31', 1000, 0, TRUE)
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- 4. Update Existing Flights with Aircraft Models and Airport Codes
UPDATE flights SET 
    aircraft_model = 'Airbus A350',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A350' LIMIT 1),
    source_airport_code = 'DEL',
    destination_airport_code = 'BOM'
WHERE flight_number = 'AI-101';

UPDATE flights SET 
    aircraft_model = 'Airbus A320neo',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
    source_airport_code = 'DEL',
    destination_airport_code = 'BOM'
WHERE flight_number = '6E-204';

UPDATE flights SET 
    aircraft_model = 'Boeing 787-9',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 787-9' LIMIT 1),
    source_airport_code = 'BOM',
    destination_airport_code = 'BLR'
WHERE flight_number = 'UK-820';

UPDATE flights SET 
    aircraft_model = 'Airbus A321neo',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321neo' LIMIT 1),
    source_airport_code = 'BLR',
    destination_airport_code = 'DEL'
WHERE flight_number = 'AI-405';

UPDATE flights SET 
    aircraft_model = 'Boeing 737 MAX 8',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 737 MAX 8' LIMIT 1),
    source_airport_code = 'DEL',
    destination_airport_code = 'GOI'
WHERE flight_number = 'SG-302';

UPDATE flights SET 
    aircraft_model = 'Airbus A320neo',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
    source_airport_code = 'CCU',
    destination_airport_code = 'MAA'
WHERE flight_number = '6E-551';

UPDATE flights SET 
    aircraft_model = 'Boeing 787-8',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 787-8' LIMIT 1),
    source_airport_code = 'DEL',
    destination_airport_code = 'BLR'
WHERE flight_number = 'UK-932';

UPDATE flights SET 
    aircraft_model = 'Airbus A321',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321' LIMIT 1),
    source_airport_code = 'BOM',
    destination_airport_code = 'CCU'
WHERE flight_number = 'AI-602';

-- 5. Add Demonstration Scheduled Flights for Current Week (25 Nov 2026 - 01 Dec 2026)
INSERT INTO flights (
    flight_number, airline, source, destination, source_airport_code, destination_airport_code,
    aircraft_model, aircraft_model_id, departure_time, arrival_time, price, total_seats, available_seats, status
) VALUES
-- Wednesday, 25 Nov 2026
('AI-101', 'Air India', 'Delhi', 'Mumbai', 'DEL', 'BOM', 'Airbus A350',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A350' LIMIT 1),
 '2026-11-25 06:00:00', '2026-11-25 08:15:00', 4500.00, 325, 290, 'SCHEDULED'),

('AI-105', 'Air India', 'Delhi', 'Mumbai', 'DEL', 'BOM', 'Airbus A350',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A350' LIMIT 1),
 '2026-11-25 10:30:00', '2026-11-25 12:45:00', 4800.00, 325, 310, 'SCHEDULED'),

('6E-208', 'IndiGo', 'Delhi', 'Mumbai', 'DEL', 'BOM', 'Airbus A320neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
 '2026-11-25 14:30:00', '2026-11-25 16:45:00', 4200.00, 186, 180, 'SCHEDULED'),

('UK-822', 'Vistara', 'Mumbai', 'Bangalore', 'BOM', 'BLR', 'Airbus A320neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
 '2026-11-25 16:00:00', '2026-11-25 17:45:00', 3600.00, 186, 180, 'SCHEDULED'),

('6E-1402', 'IndiGo', 'Hyderabad', 'Dubai', 'HYD', 'DXB', 'Airbus A321neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321neo' LIMIT 1),
 '2026-11-25 18:45:00', '2026-11-25 21:30:00', 14200.00, 232, 205, 'SCHEDULED'),

('AI-121', 'Air India', 'Delhi', 'London Heathrow', 'DEL', 'LHR', 'Boeing 777-300ER',
 (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 777-300ER' LIMIT 1),
 '2026-11-25 23:45:00', '2026-11-26 04:30:00', 38500.00, 396, 345, 'SCHEDULED'),

-- Thursday, 26 Nov 2026
('SG-302', 'SpiceJet', 'Delhi', 'Goa', 'DEL', 'GOI', 'Boeing 737 MAX 8',
 (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 737 MAX 8' LIMIT 1),
 '2026-11-26 07:15:00', '2026-11-26 09:45:00', 4900.00, 189, 182, 'SCHEDULED'),

('6E-711', 'IndiGo', 'Vijayawada', 'Bengaluru', 'VGA', 'BLR', 'Airbus A320neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
 '2026-11-26 08:30:00', '2026-11-26 09:50:00', 3200.00, 186, 175, 'SCHEDULED'),

('AI-542', 'Air India', 'Visakhapatnam', 'Hyderabad', 'VTZ', 'HYD', 'Airbus A320',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320' LIMIT 1),
 '2026-11-26 11:15:00', '2026-11-26 12:30:00', 2900.00, 180, 155, 'SCHEDULED'),

('AI-405', 'Air India', 'Bangalore', 'Delhi', 'BLR', 'DEL', 'Airbus A321neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321neo' LIMIT 1),
 '2026-11-26 14:00:00', '2026-11-26 16:50:00', 5800.00, 232, 210, 'SCHEDULED'),

('AI-999', 'Air India', 'Delhi', 'Mumbai', 'DEL', 'BOM', 'Airbus A320',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320' LIMIT 1),
 '2026-11-26 17:00:00', '2026-11-26 19:15:00', 4500.00, 180, 0, 'SCHEDULED'),

('6E-455', 'IndiGo', 'Mumbai', 'Bangalore', 'BOM', 'BLR', 'Airbus A321neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321neo' LIMIT 1),
 '2026-11-26 18:30:00', '2026-11-26 20:15:00', 3400.00, 232, 224, 'SCHEDULED'),

('SQ-503', 'Singapore Airlines', 'Hyderabad', 'Singapore', 'HYD', 'SIN', 'Boeing 787-10',
 (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 787-10' LIMIT 1),
 '2026-11-26 23:10:00', '2026-11-27 06:20:00', 22800.00, 330, 298, 'SCHEDULED'),

-- Friday, 27 Nov 2026
('6E-551', 'IndiGo', 'Kolkata', 'Chennai', 'CCU', 'MAA', 'Airbus A320neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
 '2026-11-27 08:30:00', '2026-11-27 10:50:00', 4200.00, 186, 180, 'SCHEDULED'),

('AI-840', 'Air India', 'Hyderabad', 'Delhi', 'HYD', 'DEL', 'Airbus A320',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320' LIMIT 1),
 '2026-11-27 09:00:00', '2026-11-27 11:20:00', 5100.00, 180, 175, 'SCHEDULED'),

('SG-999', 'SpiceJet', 'Delhi', 'Mumbai', 'DEL', 'BOM', 'Boeing 737-800',
 (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 737-800' LIMIT 1),
 '2026-11-27 12:00:00', '2026-11-27 14:15:00', 4200.00, 189, 100, 'CANCELLED'),

('6E-654', 'IndiGo', 'Hyderabad', 'Delhi', 'HYD', 'DEL', 'Airbus A321neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321neo' LIMIT 1),
 '2026-11-27 13:00:00', '2026-11-27 15:15:00', 4900.00, 232, 226, 'SCHEDULED'),

('AI-407', 'Air India', 'Bangalore', 'Delhi', 'BLR', 'DEL', 'Boeing 787-8',
 (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 787-8' LIMIT 1),
 '2026-11-27 15:00:00', '2026-11-27 17:45:00', 5600.00, 242, 238, 'SCHEDULED'),

('UK-932', 'Vistara', 'Delhi', 'Bangalore', 'DEL', 'BLR', 'Boeing 787-8',
 (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 787-8' LIMIT 1),
 '2026-11-27 17:00:00', '2026-11-27 19:40:00', 6100.00, 242, 190, 'SCHEDULED'),

('AI-107', 'Air India', 'Delhi', 'New York JFK', 'DEL', 'JFK', 'Boeing 777-300ER',
 (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 777-300ER' LIMIT 1),
 '2026-11-27 23:55:00', '2026-11-28 06:40:00', 58000.00, 396, 360, 'SCHEDULED'),

-- Saturday, 28 Nov 2026
('SG-412', 'SpiceJet', 'Delhi', 'Mumbai', 'DEL', 'BOM', 'Boeing 737 MAX 8',
 (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 737 MAX 8' LIMIT 1),
 '2026-11-28 08:30:00', '2026-11-28 10:45:00', 3900.00, 189, 185, 'SCHEDULED'),

('AI-602', 'Air India', 'Mumbai', 'Kolkata', 'BOM', 'CCU', 'Airbus A321',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321' LIMIT 1),
 '2026-11-28 11:30:00', '2026-11-28 14:10:00', 5500.00, 220, 195, 'SCHEDULED'),

('6E-205', 'IndiGo', 'Mumbai', 'Goa', 'BOM', 'GOI', 'Airbus A320neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
 '2026-11-28 14:15:00', '2026-11-28 15:30:00', 3500.00, 186, 178, 'SCHEDULED'),

('UK-825', 'Vistara', 'Bengaluru', 'Hyderabad', 'BLR', 'HYD', 'Airbus A320',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320' LIMIT 1),
 '2026-11-28 16:45:00', '2026-11-28 18:00:00', 3100.00, 180, 168, 'SCHEDULED'),

('6E-1406', 'IndiGo', 'Mumbai', 'Dubai', 'BOM', 'DXB', 'Airbus A321neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321neo' LIMIT 1),
 '2026-11-28 19:30:00', '2026-11-28 21:45:00', 13800.00, 232, 215, 'SCHEDULED'),

('UK-992', 'Vistara', 'Delhi', 'Mumbai', 'DEL', 'BOM', 'Boeing 787-9',
 (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 787-9' LIMIT 1),
 '2026-11-28 21:00:00', '2026-11-28 23:15:00', 5400.00, 290, 275, 'SCHEDULED'),

-- Sunday, 29 Nov 2026
('AI-501', 'Air India', 'Chennai', 'Delhi', 'MAA', 'DEL', 'Airbus A320neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
 '2026-11-29 07:00:00', '2026-11-29 09:45:00', 5200.00, 186, 180, 'SCHEDULED'),

('6E-301', 'IndiGo', 'Delhi', 'Kochi', 'DEL', 'COK', 'Airbus A321neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321neo' LIMIT 1),
 '2026-11-29 10:00:00', '2026-11-29 13:10:00', 5900.00, 232, 225, 'SCHEDULED'),

('AI-125', 'Air India', 'Mumbai', 'London Heathrow', 'BOM', 'LHR', 'Boeing 787-9',
 (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 787-9' LIMIT 1),
 '2026-11-29 13:30:00', '2026-11-29 18:45:00', 39000.00, 290, 265, 'SCHEDULED'),

('UK-860', 'Vistara', 'Goa', 'Bengaluru', 'GOI', 'BLR', 'Airbus A320',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320' LIMIT 1),
 '2026-11-29 16:30:00', '2026-11-29 17:45:00', 3800.00, 180, 175, 'SCHEDULED'),

('6E-715', 'IndiGo', 'Vijayawada', 'Hyderabad', 'VGA', 'HYD', 'Airbus A320neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
 '2026-11-29 18:15:00', '2026-11-29 19:15:00', 2800.00, 186, 180, 'SCHEDULED'),

('SQ-505', 'Singapore Airlines', 'Bengaluru', 'Singapore', 'BLR', 'SIN', 'Airbus A350',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A350' LIMIT 1),
 '2026-11-29 23:05:00', '2026-11-30 06:10:00', 21500.00, 325, 295, 'SCHEDULED'),

-- Monday, 30 Nov 2026
('6E-201', 'IndiGo', 'Delhi', 'Mumbai', 'DEL', 'BOM', 'Airbus A320neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
 '2026-11-30 06:30:00', '2026-11-30 08:45:00', 4100.00, 186, 184, 'SCHEDULED'),

('AI-409', 'Air India', 'Delhi', 'Bengaluru', 'DEL', 'BLR', 'Airbus A321neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321neo' LIMIT 1),
 '2026-11-30 09:15:00', '2026-11-30 12:00:00', 5700.00, 232, 226, 'SCHEDULED'),

('UK-830', 'Vistara', 'Hyderabad', 'Mumbai', 'HYD', 'BOM', 'Airbus A320',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320' LIMIT 1),
 '2026-11-30 12:45:00', '2026-11-30 14:15:00', 3700.00, 180, 172, 'SCHEDULED'),

('6E-555', 'IndiGo', 'Kolkata', 'Delhi', 'CCU', 'DEL', 'Airbus A320neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
 '2026-11-30 15:30:00', '2026-11-30 18:00:00', 4600.00, 186, 178, 'SCHEDULED'),

('SG-505', 'SpiceJet', 'Delhi', 'Goa', 'DEL', 'GOI', 'Boeing 737-800',
 (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 737-800' LIMIT 1),
 '2026-11-30 18:30:00', '2026-11-30 21:00:00', 4800.00, 189, 182, 'SCHEDULED'),

('AI-109', 'Air India', 'Delhi', 'New York JFK', 'DEL', 'JFK', 'Boeing 777-300ER',
 (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 777-300ER' LIMIT 1),
 '2026-11-30 23:45:00', '2026-12-01 06:30:00', 59000.00, 396, 335, 'SCHEDULED'),

-- Tuesday, 01 Dec 2026
('6E-207', 'IndiGo', 'Mumbai', 'Delhi', 'BOM', 'DEL', 'Airbus A320neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
 '2026-12-01 07:00:00', '2026-12-01 09:15:00', 4300.00, 186, 180, 'SCHEDULED'),

('AI-546', 'Air India', 'Visakhapatnam', 'Bengaluru', 'VTZ', 'BLR', 'Airbus A320',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320' LIMIT 1),
 '2026-12-01 10:15:00', '2026-12-01 11:45:00', 3400.00, 180, 165, 'SCHEDULED'),

('UK-870', 'Vistara', 'Delhi', 'Hyderabad', 'DEL', 'HYD', 'Airbus A321neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321neo' LIMIT 1),
 '2026-12-01 13:30:00', '2026-12-01 15:45:00', 5300.00, 232, 210, 'SCHEDULED'),

('6E-719', 'IndiGo', 'Bengaluru', 'Vijayawada', 'BLR', 'VGA', 'Airbus A320neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
 '2026-12-01 16:30:00', '2026-12-01 17:50:00', 3300.00, 186, 175, 'SCHEDULED'),

('6E-1410', 'IndiGo', 'Chennai', 'Dubai', 'MAA', 'DXB', 'Airbus A321neo',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321neo' LIMIT 1),
 '2026-12-01 19:15:00', '2026-12-01 22:15:00', 14500.00, 232, 210, 'SCHEDULED'),

('AI-127', 'Air India', 'Delhi', 'London Heathrow', 'DEL', 'LHR', 'Boeing 777-300ER',
 (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 777-300ER' LIMIT 1),
 '2026-12-01 23:30:00', '2026-12-02 04:15:00', 38800.00, 396, 315, 'SCHEDULED')
ON DUPLICATE KEY UPDATE 
    departure_time = VALUES(departure_time),
    arrival_time = VALUES(arrival_time),
    price = VALUES(price),
    available_seats = VALUES(available_seats),
    status = VALUES(status);

-- 6. Future Confirmed Booking for john_doe (User ID: 2) on UK-991 to test upcoming cancellations & route-restricted rescheduling
INSERT INTO bookings (pnr, user_id, flight_id, booking_date, travel_date, total_passengers, total_amount, status)
SELECT 'SK9241', 2, id, NOW(), '2026-11-10', 2, 10400.00, 'CONFIRMED'
FROM flights WHERE flight_number = 'UK-991' LIMIT 1
ON DUPLICATE KEY UPDATE pnr = pnr;

INSERT INTO passengers (booking_id, name, age, gender, seat_number, id_proof)
SELECT b.id, 'John Doe', 30, 'MALE', '12A', 'Aadhaar 1234-5678-9012'
FROM bookings b WHERE b.pnr = 'SK9241' LIMIT 1
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO passengers (booking_id, name, age, gender, seat_number, id_proof)
SELECT b.id, 'Jane Doe', 28, 'FEMALE', '12B', 'Passport Z9876543'
FROM bookings b WHERE b.pnr = 'SK9241' LIMIT 1
ON DUPLICATE KEY UPDATE name = VALUES(name);


