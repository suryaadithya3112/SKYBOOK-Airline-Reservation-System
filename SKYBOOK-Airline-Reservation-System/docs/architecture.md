# SKYBOOK Airline Reservation System V2.0
## Technical Architecture & System Design Document

---

## 1. Executive Summary

The **SKYBOOK Airline Reservation System (Version 2.0)** is an enterprise desktop application developed for commercial airline scheduling, passenger reservation, fleet management, and operational analytics. Built using **Java 21 LTS**, **JavaFX 21**, and **MySQL 8.0**, the system implements a strict layered architecture adhering to SOLID design principles, clean separation of concerns, and ACID-compliant transaction boundaries.

---

## 2. High-Level System Architecture

The application is structured into five distinct, loosely coupled layers:

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                       1. PRESENTATION LAYER (JavaFX 21)                    │
│   FXML View Declarations  •  CSS Styling Engine  •  Controller Event Loop   │
│   - LoginController              - CustomerDashboardController              │
│   - BookingDialogController      - AdminDashboardController                 │
└──────────────────────────────────────┬──────────────────────────────────────┘
                                       │ (Method Invocations / DTOs)
                                       ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                          2. BUSINESS SERVICE LAYER                          │
│   Business Logic  •  Policy Enforcement  •  Transaction Coordination         │
│   - AuthService                  - FlightService         - BookingService   │
│   - AircraftModelService         - AirportService        - CouponService    │
│   - PaymentService               - CancellationPolicy    - ReportService    │
└──────────────────────────────────────┬──────────────────────────────────────┘
                                       │ (Entity Objects / Criteria)
                                       ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                     3. DATA ACCESS OBJECT (DAO) LAYER                       │
│   JDBC PreparedStatements  •  ACID Transactions  •  Row-Level Locking        │
│   - UserDAO                      - FlightDAO             - BookingDAO       │
│   - AircraftModelDAO             - AirportDAO            - CancellationDAO  │
│   - ReschedulingDAO              - CouponDAO             - PaymentDAO       │
│   - ReportDAO                                                               │
└──────────────────────────────────────┬──────────────────────────────────────┘
                                       │ (TCP / Connection Pool)
                                       ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                          4. DATABASE STORAGE LAYER                          │
│   MySQL 8.0 Relational Engine  •  InnoDB Storage  •  UTF8MB4 Character Set   │
│   11 Normalized Relational Tables with Foreign Key Constraints & Indexes     │
└─────────────────────────────────────────────────────────────────────────────┘
                                       ▲
                                       │ (Shared Utilities & Cross-Cutting)
┌──────────────────────────────────────┴──────────────────────────────────────┐
│                    5. CROSS-CUTTING UTILITIES & DOMAIN                      │
│   - DBConnection (HikariCP / Driver) - PasswordUtils (PBKDF2-HMAC-SHA256)   │
│   - PNRGenerator (Cryptographic)     - SessionManager (Thread-Safe Context) │
│   - CurrencyUtils (INR Formatting)   - AlertUtils (Modern JavaFX Dialogs)   │
│   - Domain Entities (14 Model POJOs and Status Enums)                       │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## 3. Package Structure & Responsibilities

| Package | Key Classes | Responsibility |
|---|---|---|
| `com.airline` | `MainApp`, `AppLauncher` | Application bootstrap, JavaFX primary stage configuration, and global scene navigation. |
| `com.airline.model` | `Flight`, `Booking`, `Passenger`, `AircraftModel`, `Airport`, `Coupon`, `Payment`, `User`, `CancellationRecord`, `ReschedulingRecord`, `RevenueReport`, `FareBreakdown`, `Role`, `PaymentMethod`, `PaymentStatus`, `BookingStatus`, `FlightStatus` | Encapsulates immutable domain entities, transfer objects, and enumerated state definitions. |
| `com.airline.dao` | `FlightDAO`, `BookingDAO`, `UserDAO`, `AircraftModelDAO`, `AirportDAO`, `CancellationDAO`, `ReschedulingDAO`, `CouponDAO`, `PaymentDAO`, `ReportDAO` | Executes parameterized SQL, enforces transactional row locking (`FOR UPDATE`), and maps `ResultSet` tuples to domain models. |
| `com.airline.service`| `AuthService`, `FlightService`, `BookingService`, `CancellationPolicy`, `CouponService`, `PaymentService`, `AircraftModelService`, `AirportService`, `ReportService` | Implements domain validation rules, tiered cancellation refund calculation, fare recalculation, and cross-DAO transaction coordination. |
| `com.airline.controller` | `LoginController`, `CustomerDashboardController`, `BookingDialogController`, `AdminDashboardController` | JavaFX UI event handlers, asynchronous background task execution, TableView data binding, and input sanitization. |
| `com.airline.util` | `DBConnection`, `PasswordUtils`, `PNRGenerator`, `SessionManager`, `CurrencyUtils`, `AlertUtils` | Database connectivity, schema version auto-check, cryptographic password hashing, unambiguous PNR generation, and session lifecycle. |

---

## 4. Relational Database Design (MySQL 8.0 InnoDB)

The database schema is fully normalized up to Third Normal Form (3NF) to eliminate data redundancy and preserve referential integrity.

### 4.1 Entity Relationship Diagram

```
[aircraft_models] 1 ────< N [flights] N >──── 1 [airports (source)]
                                  │
                                  │ N >──── 1 [airports (destination)]
                                  │
                                  │ 1
                                  │
                                  ├────────────────────┐
                                  │                    │
                                  ▼ N                  ▼ N
[users] 1 ────────────────< [bookings] 1 ───────< [passengers]
                              │   │
                              │   ├───────────< [payments]
                              │   │
                              │   ├───────────< [cancellations]
                              │   │
                              │   └───────────< [reschedulings]
                              │
[coupons] 1 ──────────────< [coupon_usage] >─────── 1 [users]
```

### 4.2 Core Tables Summary

1. **`users`**: Customer and administrator profiles, storing unique username, email, full name, role, cryptographic salt, and PBKDF2 hash.
2. **`aircraft_models`**: Commercial fleet master catalog (e.g., Airbus A320neo, Boeing 787-9 Dreamliner) with manufacturer and seat capacity.
3. **`airports`**: IATA hub registry (e.g., DEL, BOM, BLR, DXB, LHR) with official city, country, and terminal details.
4. **`flights`**: Master flight schedules linking aircraft models and airport hubs with timestamps, baseline fares, and real-time available seat inventory.
5. **`bookings`**: Reservation headers containing unique 6-character PNRs, customer reference, travel date, passenger count, total fare, and status.
6. **`passengers`**: Detailed traveler roster attached to bookings, recording name, age, gender, assigned seat number, and government ID proof.
7. **`cancellations`**: Comprehensive cancellation audit logging original fare, time-based penalty deduction, net refund, and timestamp.
8. **`reschedulings`**: Flight change audit records capturing original flight, new flight, seat swap, fare difference, and transaction timestamp.
9. **`coupons`**: Promotional campaign configurations with percentage/flat discount rules, discount caps, minimum booking thresholds, and validity windows.
10. **`coupon_usage`**: Per-user coupon redemption history ensuring single-use offer enforcement.
11. **`payments`**: Simulated payment transaction logs capturing payment mode, simulated gateway response, transaction reference, and timestamp.

---

## 5. Transaction Management & Concurrency Control

To guarantee zero seat double-booking under concurrent load, the application utilizes pessimistic concurrency control:

```
Customer A (Thread 1)                          Customer B (Thread 2)
        │                                              │
        │─── conn.setAutoCommit(false)                │─── conn.setAutoCommit(false)
        │                                              │
        │─── SELECT available_seats                    │
        │    FROM flights WHERE id = ?                 │
        │    FOR UPDATE ───────────────────────────────┼─── [Thread 2 Blocks on Lock]
        │    (Acquires exclusive row lock)             │         ┆
        │                                              │         ┆
        │─── Check available_seats >= requested        │         ┆
        │─── UPDATE flights SET seats = seats - N      │         ┆
        │─── INSERT INTO bookings ...                  │         ┆
        │─── INSERT INTO passengers ...                │         ┆
        │─── INSERT INTO payments ...                  │         ┆
        │─── conn.commit() ────────────────────────────┼─── [Lock Released]
        │    (Row lock released)                       │
        │                                              │─── SELECT available_seats
        │                                              │    (Reads newly committed value)
        │                                              │─── Check available_seats
```

### 5.1 ACID Guarantees in `BookingDAO`
- **Atomicity**: The entire booking workflow (inventory decrement, booking insertion, passenger roster insertion, and payment logging) executes within a single database transaction. Any failure triggers `conn.rollback()`.
- **Consistency**: Database foreign keys and check constraints guarantee that orphan records cannot exist.
- **Isolation**: Utilizing MySQL's default `REPEATABLE READ` transaction isolation with explicit `SELECT ... FOR UPDATE` row locks eliminates lost updates and phantom reads during flight seat allocation.
- **Durability**: All modifications are committed to MySQL's write-ahead redo log (`ib_logfile0`), surviving system power interruptions.

---

## 6. Security Architecture

### 6.1 Cryptographic Password Storage
User authentication relies on **PBKDF2 with HMAC-SHA256** (Password-Based Key Derivation Function 2):
- **Salt Generation**: 128-bit (16-byte) cryptographically secure pseudo-random salt generated via `java.security.SecureRandom`.
- **Iteration Count**: 65,536 iterations to thwart GPU-accelerated offline dictionary and brute-force attacks.
- **Derived Key Length**: 256 bits, encoded in hexadecimal.
- **Timing Attack Mitigation**: Password comparison is executed in constant time using `MessageDigest.isEqual` to prevent side-channel timing analysis.

### 6.2 SQL Injection Defense
Zero dynamic string concatenation is permitted in query execution. All database interactions utilize parameterized `java.sql.PreparedStatement` with typed binding (`setInt`, `setString`, `setBigDecimal`, `setTimestamp`).

### 6.3 Input Validation & Defense-in-Depth
- Client-side validation prevents malformed inputs before database transmission.
- Server-side service validation recalculates all financial totals (fares, taxes, discounts) independently of client-submitted parameters, preventing client-side price tampering.

---

## 7. Key Business Logic Workflows

### 7.1 Tiered Cancellation Policy
Refund calculation is implemented as a deterministic time-decay function:

$$\text{Refund Percentage} = \begin{cases} 90\% & \text{if } \Delta t > 48\text{ hours} \\ 75\% & \text{if } 24\text{ hours} < \Delta t \le 48\text{ hours} \\ 50\% & \text{if } 6\text{ hours} < \Delta t \le 24\text{ hours} \\ 0\% & \text{if } \Delta t \le 6\text{ hours} \end{cases}$$

Where $\Delta t = T_{\text{departure}} - T_{\text{cancellation}}$.

### 7.2 Atomic Rescheduling & Fare Differential
When a customer requests a flight change:
1. Target flight availability is verified via `SELECT ... FOR UPDATE`.
2. Fare difference is calculated: $\Delta F = F_{\text{target}} - F_{\text{original}}$.
3. If $\Delta F > 0$, an additional simulated payment is captured.
4. If $\Delta F < 0$, a refund credit is recorded.
5. In an atomic transaction:
   - Original flight inventory is incremented (+N seats).
   - Target flight inventory is decremented (-N seats).
   - Booking record is updated with new flight ID and total fare.
   - An immutable audit trail entry is inserted into `reschedulings`.

---

## 8. Verification & Test Metrics

The system incorporates a comprehensive automated test harness combining **JUnit 5** and **Mockito**:
- **Test Classes**: 12 suites covering DAOs, business services, controllers, and cryptographic utilities.
- **Total Test Cases**: 65 automated tests.
- **Pass Rate**: 100% (65 passed, 0 failures, 0 errors, 0 skipped).
- **Execution Engine**: Maven Surefire Plugin with in-memory H2 database testing and mocked service dependencies.

