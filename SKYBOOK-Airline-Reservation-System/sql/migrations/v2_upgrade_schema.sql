-- ========================================================
-- SkyWings to SKYBOOK Version 2.0 - Database Migration
-- Target Database: MySQL 8.0+
-- Preserves all existing records, users, flights, and bookings
-- ========================================================

USE airline_db;

-- 1. Aircraft Models Catalog
CREATE TABLE IF NOT EXISTS aircraft_models (
    id INT AUTO_INCREMENT PRIMARY KEY,
    model_name VARCHAR(100) NOT NULL UNIQUE,
    manufacturer VARCHAR(50) NOT NULL,
    default_capacity INT NOT NULL CHECK (default_capacity > 0),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Airports Catalog with IATA 3-letter codes
CREATE TABLE IF NOT EXISTS airports (
    id INT AUTO_INCREMENT PRIMARY KEY,
    airport_code VARCHAR(10) NOT NULL UNIQUE,
    airport_name VARCHAR(150) NOT NULL,
    city VARCHAR(100) NOT NULL,
    country VARCHAR(100) NOT NULL,
    terminal_information VARCHAR(100) DEFAULT 'Terminal 1 / 2',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_airport_code (airport_code),
    INDEX idx_airport_city (city)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Coupons & Promotional Discounts Table
CREATE TABLE IF NOT EXISTS coupons (
    id INT AUTO_INCREMENT PRIMARY KEY,
    coupon_code VARCHAR(30) NOT NULL UNIQUE,
    description VARCHAR(255),
    discount_type ENUM('PERCENTAGE', 'FLAT') NOT NULL,
    discount_value DECIMAL(10, 2) NOT NULL CHECK (discount_value > 0),
    maximum_discount DECIMAL(10, 2) NULL,
    minimum_booking_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    valid_from DATE NOT NULL,
    valid_until DATE NOT NULL,
    usage_limit INT NOT NULL DEFAULT 1000,
    used_count INT NOT NULL DEFAULT 0,
    active_status BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_coupon_code (coupon_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Coupon Usage Audit Ledger
CREATE TABLE IF NOT EXISTS coupon_usage (
    id INT AUTO_INCREMENT PRIMARY KEY,
    coupon_id INT NOT NULL,
    user_id INT NOT NULL,
    booking_id INT NOT NULL,
    discount_applied DECIMAL(10, 2) NOT NULL,
    used_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_usage_coupon FOREIGN KEY (coupon_id) REFERENCES coupons(id) ON DELETE RESTRICT,
    CONSTRAINT fk_usage_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_usage_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. Simulated Payment Transactions Ledger
CREATE TABLE IF NOT EXISTS payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT NOT NULL,
    transaction_reference VARCHAR(60) NOT NULL UNIQUE,
    payment_method ENUM('UPI', 'CREDIT_CARD', 'DEBIT_CARD', 'NET_BANKING', 'WALLET') NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    payment_status ENUM('SUCCESS', 'FAILED', 'CANCELLED', 'REFUNDED') NOT NULL DEFAULT 'SUCCESS',
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes VARCHAR(255) DEFAULT 'DEMO PAYMENT - NO REAL MONEY CHARGED',
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    INDEX idx_payment_tx (transaction_reference)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. Booking Cancellation & Refund Records
CREATE TABLE IF NOT EXISTS cancellation_records (
    id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT NOT NULL UNIQUE,
    original_amount DECIMAL(10, 2) NOT NULL,
    cancellation_fee DECIMAL(10, 2) NOT NULL,
    refund_amount DECIMAL(10, 2) NOT NULL,
    refund_status VARCHAR(40) NOT NULL DEFAULT 'SIMULATED_REFUND_PROCESSED',
    cancellation_reason VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cancel_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. Flight Rescheduling History
CREATE TABLE IF NOT EXISTS rescheduling_history (
    id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT NOT NULL,
    old_flight_id INT NOT NULL,
    new_flight_id INT NOT NULL,
    old_amount DECIMAL(10, 2) NOT NULL,
    new_amount DECIMAL(10, 2) NOT NULL,
    fare_difference DECIMAL(10, 2) NOT NULL,
    rescheduling_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'COMPLETED',
    CONSTRAINT fk_resched_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    CONSTRAINT fk_resched_old_flight FOREIGN KEY (old_flight_id) REFERENCES flights(id) ON DELETE CASCADE,
    CONSTRAINT fk_resched_new_flight FOREIGN KEY (new_flight_id) REFERENCES flights(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. Safely Alter 'flights' table to add aircraft and airport codes
-- In MySQL, conditional column addition:
SET @dbname = DATABASE();
SET @tablename = 'flights';

SET @colname = 'aircraft_model_id';
SET @preparedStatement = (SELECT IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @colname) > 0,
    'SELECT 1',
    'ALTER TABLE flights ADD COLUMN aircraft_model_id INT NULL'
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

SET @colname = 'aircraft_model';
SET @preparedStatement = (SELECT IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @colname) > 0,
    'SELECT 1',
    'ALTER TABLE flights ADD COLUMN aircraft_model VARCHAR(100) NULL'
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

SET @colname = 'source_airport_code';
SET @preparedStatement = (SELECT IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @colname) > 0,
    'SELECT 1',
    'ALTER TABLE flights ADD COLUMN source_airport_code VARCHAR(10) NULL'
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

SET @colname = 'destination_airport_code';
SET @preparedStatement = (SELECT IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @colname) > 0,
    'SELECT 1',
    'ALTER TABLE flights ADD COLUMN destination_airport_code VARCHAR(10) NULL'
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 9. Safely Alter 'bookings' table to add fare breakdown and coupon code
SET @tablename = 'bookings';

SET @colname = 'base_amount';
SET @preparedStatement = (SELECT IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @colname) > 0,
    'SELECT 1',
    'ALTER TABLE bookings ADD COLUMN base_amount DECIMAL(10, 2) DEFAULT 0.00'
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

SET @colname = 'discount_amount';
SET @preparedStatement = (SELECT IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @colname) > 0,
    'SELECT 1',
    'ALTER TABLE bookings ADD COLUMN discount_amount DECIMAL(10, 2) DEFAULT 0.00'
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

SET @colname = 'tax_amount';
SET @preparedStatement = (SELECT IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @colname) > 0,
    'SELECT 1',
    'ALTER TABLE bookings ADD COLUMN tax_amount DECIMAL(10, 2) DEFAULT 0.00'
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

SET @colname = 'coupon_code';
SET @preparedStatement = (SELECT IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @colname) > 0,
    'SELECT 1',
    'ALTER TABLE bookings ADD COLUMN coupon_code VARCHAR(30) NULL'
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- Ensure bookings.status allows COMPLETED status
ALTER TABLE bookings MODIFY COLUMN status ENUM('CONFIRMED', 'CANCELLED', 'COMPLETED') NOT NULL DEFAULT 'CONFIRMED';

-- 10. Widen password_hash to support PBKDF2WithHmacSHA256
ALTER TABLE users MODIFY COLUMN password_hash VARCHAR(255) NOT NULL;

-- 11. Relational Integrity & Duplicate Prevention Constraints
-- Safe addition of constraints if not already present
SET @preparedStatement = (SELECT IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = 'passengers' AND CONSTRAINT_NAME = 'idx_booking_seat') > 0,
    'SELECT 1',
    'ALTER TABLE passengers ADD UNIQUE KEY idx_booking_seat (booking_id, seat_number)'
));
PREPARE stmtSafe FROM @preparedStatement;
EXECUTE stmtSafe;
DEALLOCATE PREPARE stmtSafe;

SET @preparedStatement = (SELECT IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = 'flights' AND CONSTRAINT_NAME = 'fk_flights_src_airport') > 0,
    'SELECT 1',
    'ALTER TABLE flights ADD CONSTRAINT fk_flights_src_airport FOREIGN KEY (source_airport_code) REFERENCES airports(airport_code) ON DELETE RESTRICT ON UPDATE CASCADE'
));
PREPARE stmtSafe FROM @preparedStatement;
EXECUTE stmtSafe;
DEALLOCATE PREPARE stmtSafe;

SET @preparedStatement = (SELECT IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = 'flights' AND CONSTRAINT_NAME = 'fk_flights_dest_airport') > 0,
    'SELECT 1',
    'ALTER TABLE flights ADD CONSTRAINT fk_flights_dest_airport FOREIGN KEY (destination_airport_code) REFERENCES airports(airport_code) ON DELETE RESTRICT ON UPDATE CASCADE'
));
PREPARE stmtSafe FROM @preparedStatement;
EXECUTE stmtSafe;
DEALLOCATE PREPARE stmtSafe;

SET @preparedStatement = (SELECT IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = 'flights' AND CONSTRAINT_NAME = 'fk_flights_aircraft_model') > 0,
    'SELECT 1',
    'ALTER TABLE flights ADD CONSTRAINT fk_flights_aircraft_model FOREIGN KEY (aircraft_model_id) REFERENCES aircraft_models(id) ON DELETE SET NULL ON UPDATE CASCADE'
));
PREPARE stmtSafe FROM @preparedStatement;
EXECUTE stmtSafe;
DEALLOCATE PREPARE stmtSafe;



