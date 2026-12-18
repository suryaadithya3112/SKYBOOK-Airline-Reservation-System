-- ========================================================
-- SKYBOOK AIRLINE RESERVATION SYSTEM V2.0
-- Flight Schedule Update: 25 November 2026 - 01 December 2026
-- Database: MySQL 8.0+
-- Preserves all historical bookings, PNRs, and passenger manifests
-- ========================================================

USE airline_db;

-- --------------------------------------------------------
-- STEP 1: Update Unbooked Existing Flights to New Demonstration Schedule
-- (Preserves Flight IDs 21, 24, 34 which have confirmed/historical user bookings)
-- --------------------------------------------------------

-- Day 1: Wednesday, 25 November 2026
UPDATE flights SET 
    source = 'Delhi', destination = 'Mumbai',
    source_airport_code = 'DEL', destination_airport_code = 'BOM',
    aircraft_model = 'Airbus A350',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A350' LIMIT 1),
    departure_time = '2026-11-25 10:30:00', arrival_time = '2026-11-25 12:45:00',
    price = 4800.00, total_seats = 325, available_seats = 310, status = 'SCHEDULED'
WHERE flight_number = 'AI-105';

UPDATE flights SET 
    source = 'Delhi', destination = 'Mumbai',
    source_airport_code = 'DEL', destination_airport_code = 'BOM',
    aircraft_model = 'Airbus A320neo',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
    departure_time = '2026-11-25 14:30:00', arrival_time = '2026-11-25 16:45:00',
    price = 4200.00, total_seats = 186, available_seats = 180, status = 'SCHEDULED'
WHERE flight_number = '6E-208';

UPDATE flights SET 
    source = 'Mumbai', destination = 'Bangalore',
    source_airport_code = 'BOM', destination_airport_code = 'BLR',
    aircraft_model = 'Airbus A320neo',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
    departure_time = '2026-11-25 16:00:00', arrival_time = '2026-11-25 17:45:00',
    price = 3600.00, total_seats = 186, available_seats = 180, status = 'SCHEDULED'
WHERE flight_number = 'UK-822';

UPDATE flights SET 
    source = 'Hyderabad', destination = 'Dubai',
    source_airport_code = 'HYD', destination_airport_code = 'DXB',
    aircraft_model = 'Airbus A321neo',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321neo' LIMIT 1),
    departure_time = '2026-11-25 18:45:00', arrival_time = '2026-11-25 21:30:00',
    price = 14200.00, total_seats = 232, available_seats = 205, status = 'SCHEDULED'
WHERE flight_number = '6E-1402';

UPDATE flights SET 
    source = 'Delhi', destination = 'London Heathrow',
    source_airport_code = 'DEL', destination_airport_code = 'LHR',
    aircraft_model = 'Boeing 777-300ER',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 777-300ER' LIMIT 1),
    departure_time = '2026-11-25 23:45:00', arrival_time = '2026-11-26 04:30:00',
    price = 38500.00, total_seats = 396, available_seats = 345, status = 'SCHEDULED'
WHERE flight_number = 'AI-121';

-- Day 2: Thursday, 26 November 2026
UPDATE flights SET 
    source = 'Delhi', destination = 'Goa',
    source_airport_code = 'DEL', destination_airport_code = 'GOI',
    aircraft_model = 'Boeing 737 MAX 8',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 737 MAX 8' LIMIT 1),
    departure_time = '2026-11-26 07:15:00', arrival_time = '2026-11-26 09:45:00',
    price = 4900.00, total_seats = 189, available_seats = 182, status = 'SCHEDULED'
WHERE flight_number = 'SG-302';

UPDATE flights SET 
    source = 'Vijayawada', destination = 'Bengaluru',
    source_airport_code = 'VGA', destination_airport_code = 'BLR',
    aircraft_model = 'Airbus A320neo',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
    departure_time = '2026-11-26 08:30:00', arrival_time = '2026-11-26 09:50:00',
    price = 3200.00, total_seats = 186, available_seats = 175, status = 'SCHEDULED'
WHERE flight_number = '6E-711';

UPDATE flights SET 
    source = 'Visakhapatnam', destination = 'Hyderabad',
    source_airport_code = 'VTZ', destination_airport_code = 'HYD',
    aircraft_model = 'Airbus A320',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320' LIMIT 1),
    departure_time = '2026-11-26 11:15:00', arrival_time = '2026-11-26 12:30:00',
    price = 2900.00, total_seats = 180, available_seats = 155, status = 'SCHEDULED'
WHERE flight_number = 'AI-542';

UPDATE flights SET 
    source = 'Bangalore', destination = 'Delhi',
    source_airport_code = 'BLR', destination_airport_code = 'DEL',
    aircraft_model = 'Airbus A321neo',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321neo' LIMIT 1),
    departure_time = '2026-11-26 14:00:00', arrival_time = '2026-11-26 16:50:00',
    price = 5800.00, total_seats = 232, available_seats = 210, status = 'SCHEDULED'
WHERE flight_number = 'AI-405';

UPDATE flights SET 
    source = 'Mumbai', destination = 'Bangalore',
    source_airport_code = 'BOM', destination_airport_code = 'BLR',
    aircraft_model = 'Airbus A321neo',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321neo' LIMIT 1),
    departure_time = '2026-11-26 18:30:00', arrival_time = '2026-11-26 20:15:00',
    price = 3400.00, total_seats = 232, available_seats = 224, status = 'SCHEDULED'
WHERE flight_number = '6E-455';

UPDATE flights SET 
    source = 'Hyderabad', destination = 'Singapore',
    source_airport_code = 'HYD', destination_airport_code = 'SIN',
    aircraft_model = 'Boeing 787-10',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 787-10' LIMIT 1),
    departure_time = '2026-11-26 23:10:00', arrival_time = '2026-11-27 06:20:00',
    price = 22800.00, total_seats = 330, available_seats = 298, status = 'SCHEDULED'
WHERE flight_number = 'SQ-503';

-- Day 3: Friday, 27 November 2026
UPDATE flights SET 
    source = 'Kolkata', destination = 'Chennai',
    source_airport_code = 'CCU', destination_airport_code = 'MAA',
    aircraft_model = 'Airbus A320neo',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo' LIMIT 1),
    departure_time = '2026-11-27 08:30:00', arrival_time = '2026-11-27 10:50:00',
    price = 4200.00, total_seats = 186, available_seats = 180, status = 'SCHEDULED'
WHERE flight_number = '6E-551';

UPDATE flights SET 
    source = 'Hyderabad', destination = 'Delhi',
    source_airport_code = 'HYD', destination_airport_code = 'DEL',
    aircraft_model = 'Airbus A320',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320' LIMIT 1),
    departure_time = '2026-11-27 09:00:00', arrival_time = '2026-11-27 11:20:00',
    price = 5100.00, total_seats = 180, available_seats = 175, status = 'SCHEDULED'
WHERE flight_number = 'AI-840';

UPDATE flights SET 
    source = 'Hyderabad', destination = 'Delhi',
    source_airport_code = 'HYD', destination_airport_code = 'DEL',
    aircraft_model = 'Airbus A321neo',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321neo' LIMIT 1),
    departure_time = '2026-11-27 13:00:00', arrival_time = '2026-11-27 15:15:00',
    price = 4900.00, total_seats = 232, available_seats = 226, status = 'SCHEDULED'
WHERE flight_number = '6E-654';

UPDATE flights SET 
    source = 'Bangalore', destination = 'Delhi',
    source_airport_code = 'BLR', destination_airport_code = 'DEL',
    aircraft_model = 'Boeing 787-8',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 787-8' LIMIT 1),
    departure_time = '2026-11-27 15:00:00', arrival_time = '2026-11-27 17:45:00',
    price = 5600.00, total_seats = 242, available_seats = 238, status = 'SCHEDULED'
WHERE flight_number = 'AI-407';

UPDATE flights SET 
    source = 'Delhi', destination = 'Bangalore',
    source_airport_code = 'DEL', destination_airport_code = 'BLR',
    aircraft_model = 'Boeing 787-8',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 787-8' LIMIT 1),
    departure_time = '2026-11-27 17:00:00', arrival_time = '2026-11-27 19:40:00',
    price = 6100.00, total_seats = 242, available_seats = 190, status = 'SCHEDULED'
WHERE flight_number = 'UK-932';

-- Day 4: Saturday, 28 November 2026
UPDATE flights SET 
    source = 'Delhi', destination = 'Mumbai',
    source_airport_code = 'DEL', destination_airport_code = 'BOM',
    aircraft_model = 'Boeing 737 MAX 8',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 737 MAX 8' LIMIT 1),
    departure_time = '2026-11-28 08:30:00', arrival_time = '2026-11-28 10:45:00',
    price = 3900.00, total_seats = 189, available_seats = 185, status = 'SCHEDULED'
WHERE flight_number = 'SG-412';

UPDATE flights SET 
    source = 'Mumbai', destination = 'Kolkata',
    source_airport_code = 'BOM', destination_airport_code = 'CCU',
    aircraft_model = 'Airbus A321',
    aircraft_model_id = (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A321' LIMIT 1),
    departure_time = '2026-11-28 11:30:00', arrival_time = '2026-11-28 14:10:00',
    price = 5500.00, total_seats = 220, available_seats = 195, status = 'SCHEDULED'
WHERE flight_number = 'AI-602';


-- --------------------------------------------------------
-- STEP 2: Insert Additional Demonstration Flights to Complete the Week
-- (Using ON DUPLICATE KEY UPDATE so script is idempotent and safe)
-- --------------------------------------------------------

INSERT INTO flights (
    flight_number, airline, source, destination, source_airport_code, destination_airport_code,
    aircraft_model, aircraft_model_id, departure_time, arrival_time, price, total_seats, available_seats, status
) VALUES

-- Day 1: Wednesday, 25 November 2026 (Additional flights including early departed demo flight)
('AI-101', 'Air India', 'Delhi', 'Mumbai', 'DEL', 'BOM', 'Airbus A350',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A350' LIMIT 1),
 '2026-11-25 06:00:00', '2026-11-25 08:15:00', 4500.00, 325, 290, 'SCHEDULED'),

-- Day 3: Friday, 27 November 2026 (International JFK departure)
('AI-107', 'Air India', 'Delhi', 'New York JFK', 'DEL', 'JFK', 'Boeing 777-300ER',
 (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 777-300ER' LIMIT 1),
 '2026-11-27 23:55:00', '2026-11-28 06:40:00', 58000.00, 396, 360, 'SCHEDULED'),

-- Day 4: Saturday, 28 November 2026 (Additional weekend schedules)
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

-- Day 5: Sunday, 29 November 2026 (Full Sunday schedule)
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

-- Day 6: Monday, 30 November 2026 (Month-boundary transitions)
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

-- Day 7: Tuesday, 01 December 2026 (December boundary)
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
 '2026-12-01 23:30:00', '2026-12-02 04:15:00', 38800.00, 396, 315, 'SCHEDULED'),

-- Demonstration Edge-Case Test Flights:
-- 1. Fully booked flight for testing seat capacity restrictions (0 available seats)
('AI-999', 'Air India', 'Delhi', 'Mumbai', 'DEL', 'BOM', 'Airbus A320',
 (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320' LIMIT 1),
 '2026-11-26 17:00:00', '2026-11-26 19:15:00', 4500.00, 180, 0, 'SCHEDULED'),

-- 2. Cancelled flight for testing cancellation exclusions
('SG-999', 'SpiceJet', 'Delhi', 'Mumbai', 'DEL', 'BOM', 'Boeing 737-800',
 (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 737-800' LIMIT 1),
 '2026-11-27 12:00:00', '2026-11-27 14:15:00', 4200.00, 189, 100, 'CANCELLED')

ON DUPLICATE KEY UPDATE 
    source = VALUES(source),
    destination = VALUES(destination),
    source_airport_code = VALUES(source_airport_code),
    destination_airport_code = VALUES(destination_airport_code),
    aircraft_model = VALUES(aircraft_model),
    aircraft_model_id = VALUES(aircraft_model_id),
    departure_time = VALUES(departure_time),
    arrival_time = VALUES(arrival_time),
    price = VALUES(price),
    total_seats = VALUES(total_seats),
    available_seats = VALUES(available_seats),
    status = VALUES(status);
