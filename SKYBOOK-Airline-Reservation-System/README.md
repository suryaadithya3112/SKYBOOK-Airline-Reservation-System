# ✈ SKYBOOK - Airline Reservation & Operations Management System (Version 2.0)

A desktop enterprise application built with **Java 21**, **JavaFX 21**, **MySQL 8.0**, **JDBC**, **Maven**, and **JUnit 5**. Designed with a clean layered enterprise architecture, redBus/AbhiBus-inspired travel-booking usability, atomic ACID transactions, and a modular structure suitable for a group of five students to present to faculty.

---

## 🌟 Version 2.0 Key Highlights & Upgrades

1. **Commercial Aircraft Fleet Management**:
   - Pre-loaded with official commercial aircraft models from **Airbus** (`A319`, `A320`, `A320neo`, `A321`, `A321neo`, `A330`, `A350`, `A380`) and **Boeing** (`737-800`, `737 MAX 8`, `747-8`, `777-300ER`, `787-8`, `787-9`, `787-10`).
   - Every flight displays its assigned aircraft model across customer search cards, scheduled flight tables, booking modals, boarding passes, and admin controls.
   - Dynamic fleet management in Admin portal (add/edit aircraft models with seating capacities and configurations).

2. **Official IATA 3-Letter Airport Hubs**:
   - Integrated airport master registry featuring official IATA codes:
     - **Domestic Hubs**: `DEL` (Delhi), `BOM` (Mumbai), `BLR` (Bengaluru), `HYD` (Hyderabad), `MAA` (Chennai), `CCU` (Kolkata), `VTZ` (Visakhapatnam), `VGA` (Vijayawada), `COK` (Kochi), `GOI` (Goa).
     - **International Hubs**: `DXB` (Dubai), `SIN` (Singapore), `LHR` (London Heathrow), `JFK` (New York JFK).
   - Searchable airport dropdowns with city and code display (`DEL – New Delhi (Indira Gandhi Intl)`).
   - Strict route validation preventing source and destination from matching.

3. **Multi-Factor Flight Search Engine & Card UI**:
   - Comprehensive filter sidebar: Aircraft Manufacturer (Airbus / Boeing), Model, Price Range Slider, Departure / Arrival Time Windows, Airline, Origin, Destination, Travel Date.
   - Modern flight cards showing airline branding, route arrow, departure/arrival timestamps, aircraft model pill, seat occupancy badge, and unit fare.
   - "All Scheduled Flights" tab allowing instant browsing of the full flight schedule.

4. **Tiered Cancellation Policy with Configurable Rules**:
   - Time-based refund calculation:
     - **> 48 hours before departure**: 90% refund (10% cancellation charge).
     - **24 to 48 hours before departure**: 75% refund (25% cancellation charge).
     - **6 to 24 hours before departure**: 50% refund (50% cancellation charge).
     - **< 6 hours before departure**: No refund (100% cancellation charge).
   - Atomic seat restoration back to flight inventory within a database transaction.
   - Complete audit trail stored in `cancellations` table.

5. **Atomic Flight Rescheduling Engine**:
   - Customers can reschedule confirmed reservations to any future scheduled flight with available seats.
   - Dynamic **Fare Difference** calculation:
     - $\text{Fare Difference} = \text{New Flight Fare} - \text{Original Flight Fare}$.
     - Automatically handles additional payment required (if new flight is higher) or simulated refund (if lower).
   - Atomic inventory update using `SELECT ... FOR UPDATE` locking to prevent overbooking.
   - Complete rescheduling history stored in `reschedulings` table.

6. **Simulated Payment Gateway (Demo Environment)**:
   - Multi-method fake payment interface: **UPI / QR Code**, **Credit / Debit Card**, **Net Banking**, and **Mobile Wallet**.
   - Realistic client and server-side payment validation ensuring valid demo credentials before initiating confirmation.
   - Prominent educational disclaimer banner on all payment screens:
     > **"DEMO PAYMENT – NO REAL MONEY WILL BE CHARGED"**
   - Unique transaction reference generator (`TXN-PAY-XXXXXX`) logged into the `payments` audit table upon successful processing.

7. **Promotional Coupon & Discount System**:
   - Sample active coupons:
     - `WELCOME10`: 10% discount up to ₹1,000 (new user offer).
     - `FLY500`: Flat ₹500 off on bookings of ₹3,000+.
     - `AIRLINE15`: 15% discount up to ₹2,000.
     - `STUDENT20`: 20% discount up to ₹2,500.
     - `TRAVEL1000`: Flat ₹1,000 off on bookings of ₹8,000+.
   - **Backend Fare Verification**: Never trusts frontend values; recalculates base fare, taxes (₹250/passenger), coupon discount caps, and minimum spend in `CouponService`.
   - Global usage limits and customer per-user single-use validation tracked in `coupon_usage`.

8. **Printable Boarding Pass & E-Ticket**:
   - Confirmation step with a boarding pass card displaying PNR, flight number, aircraft model, route, travel date, passenger roster with seats, and payment status.
   - One-click export button saving a formatted `.txt` e-ticket boarding pass.

9. **Enterprise Administration Portal (8 Management Tabs)**:
   - **Flight Schedules & Fleet CRUD**: Schedule and edit flights with aircraft model and airport dropdowns.
   - **Aircraft Fleet Catalog**: Add and manage commercial aircraft models.
   - **Airports Master Registry**: Add and manage airport hubs and IATA codes.
   - **All Reservations Manifest**: Search bookings by PNR or customer name, view passenger manifests, and cancel bookings with policy rules.
   - **Cancellations & Rescheduling Audit**: Dual-table audit log tracking all refunds, penalties, and reschedule history.
   - **Promotional Coupons**: Create and configure discount campaigns.
   - **Simulated Payments Audit**: Review all simulated payment transactions and gateway audit notes.
   - **Revenue & Analytics Reports**: Real-time KPI metric cards (Total Revenue, Total Bookings, Confirmed, Cancelled, Passengers) and flight-wise occupancy breakdown.

---

## 🏛 Layered Architecture

```
                    +------------------------------------------------------+
                    |             JavaFX 21 Presentation Layer             |
                    |   (FXML Views, CSS Styling, Dynamic Controllers)     |
                    +--------------------------+---------------------------+
                                               |
                                               v
                    +------------------------------------------------------+
                    |                     Service Layer                    |
                    |  - AuthService          - FlightService              |
                    |  - BookingService       - AircraftModelService       |
                    |  - AirportService       - CouponService              |
                    |  - PaymentService       - ReportService              |
                    +--------------------------+---------------------------+
                                               |
                                               v
                    +------------------------------------------------------+
                    |                       DAO Layer                      |
                    |  (PreparedStatements, ACID Transactions, Row Locks)   |
                    |  - UserDAO              - FlightDAO                  |
                    |  - AircraftModelDAO     - AirportDAO                 |
                    |  - BookingDAO           - CancellationDAO            |
                    |  - ReschedulingDAO      - CouponDAO                  |
                    |  - PaymentDAO           - ReportDAO                  |
                    +--------------------------+---------------------------+
                                               |
                                               v
                    +------------------------------------------------------+
                    |                 MySQL 8.0 Database                   |
                    |   (8 Normalized Relational Tables + Foreign Keys)    |
                    +------------------------------------------------------+
```

### Shared Domain Packages:
- **`com.airline.model`**: Domain entities (`Flight`, `AircraftModel`, `Airport`, `Booking`, `Passenger`, `CancellationRecord`, `CancellationQuote`, `ReschedulingRecord`, `ReschedulingQuote`, `Coupon`, `FareBreakdown`, `Payment`, `User`, `RevenueReport`).
- **`com.airline.util`**: Cross-cutting utilities (`DBConnection`, `SessionManager`, `PasswordUtils`, `PNRGenerator`, `AlertUtils`).

---

## 🗄 Relational Database Schema

```
 +--------------------+       +---------------------+
 |  aircraft_models   |       |       airports      |
 +--------------------+       +---------------------+
 | id (PK)            |       | id (PK)             |
 | model_name (UQ)    |       | airport_code (UQ)   |
 | manufacturer       |       | airport_name        |
 | default_capacity   |       | city, country       |
 | created_at         |       | terminal_info       |
 +---------+----------+       +----------+----------+
           |                             |
           +--------------+--------------+
                          |
                          v
               +----------------------+
               |       flights        |
               +----------------------+
               | id (PK)              |
               | flight_number (UQ)   |
               | airline              |
               | source, destination  |
               | source_airport_code  |
               | dest_airport_code    |
               | aircraft_model       |
               | aircraft_model_id(FK)|
               | departure_time       |
               | arrival_time         |
               | price                |
               | total_seats          |
               | available_seats      |
               | status               |
               +----------+-----------+
                          |
                          v
 +--------------------+   |   +---------------------+
 |       users        |   |   |       coupons       |
 +--------------------+   |   +---------------------+
 | id (PK)            |   |   | id (PK)             |
 | username (UQ)      |   |   | coupon_code (UQ)    |
 | password_hash      |   |   | discount_type       |
 | salt               |   |   | discount_value      |
 | full_name, email   |   |   | maximum_discount    |
 | role (ADMIN/USER)  |   |   | min_booking_amount  |
 +---------+----------+   |   | valid_from, valid_to|
           |              |   | usage_limit, used   |
           +-------+------+   +----------+----------+
                   |                     |
                   v                     v
         +-------------------------------------+
         |              bookings               |
         +-------------------------------------+
         | id (PK)                             |
         | pnr (UQ)                            |
         | user_id (FK -> users.id)            |
         | flight_id (FK -> flights.id)        |
         | travel_date                         |
         | total_passengers                    |
         | total_amount                        |
         | status (CONFIRMED / CANCELLED)      |
         | booking_date, cancellation_date     |
         +------+-----------+-----------+------+
                |           |           |
                v           v           v
  +---------------+   +-----------+   +-------------------+
  |  passengers   |   | payments  |   |   cancellations   |
  +---------------+   +-----------+   +-------------------+
  | id (PK)       |   | id (PK)   |   | id (PK)           |
  | booking_id(FK)|   | booking_id|   | booking_id (FK)   |
  | name, age     |   | tx_ref    |   | original_amount   |
  | gender, seat  |   | method    |   | cancellation_fee  |
  | id_proof      |   | amount    |   | refund_amount     |
  +---------------+   | status    |   | refund_status     |
                      | tx_date   |   | reason, created_at|
                      +-----------+   +-------------------+
```

---

## 📂 Source Code & File Organization

```
Airline reservation system/
├── pom.xml                                     # Maven build file (Java 21, JavaFX 21, MySQL 8.3, H2, JUnit 5)
├── mvnw.cmd                                    # Windows Maven Wrapper
├── setup_db.bat                                # Fresh database initialization script
├── upgrade_db_v2.bat                           # Non-destructive Version 2.0 incremental migration script
├── run.bat                                     # Launch script (Maven JavaFX plugin)
├── run-jar.bat                                 # Launch script (Standalone shaded Uber JAR)
├── db.properties                               # Local MySQL connection configuration
├── db.properties.example                       # Template credentials file
│
├── sql/
│   ├── schema.sql                              # Baseline schema (Users, Flights, Bookings, Passengers)
│   ├── seed_data.sql                           # Baseline sample records
│   └── migrations/
│       ├── v2_upgrade_schema.sql               # Incremental DDL migration for Version 2.0 tables
│       └── v2_seed_data.sql                    # Initial fleet, airports, coupons, and sample flights
│
├── src/main/java/com/airline/
│   ├── MainApp.java                            # JavaFX application entry point & view navigator
│   ├── AppLauncher.java                        # Fat JAR bootstrap launcher
│   │
│   ├── model/
│   │   ├── AircraftModel.java                  # Commercial fleet entity (Airbus, Boeing)
│   │   ├── Airport.java                        # Airport hub entity with IATA 3-letter codes
│   │   ├── Flight.java                         # Flight schedule with assigned aircraft & airport codes
│   │   ├── FlightFilterCriteria.java           # Multi-factor search criteria filter object
│   │   ├── Booking.java                        # Reservation header with PNR & joined fields
│   │   ├── Passenger.java                      # Individual traveler entity
│   │   ├── CancellationQuote.java              # Preview quote for cancellation refund & fee
│   │   ├── CancellationRecord.java             # Persisted cancellation audit record
│   │   ├── ReschedulingQuote.java              # Preview quote for flight reschedule fare difference
│   │   ├── ReschedulingRecord.java             # Persisted flight reschedule audit record
│   │   ├── Coupon.java                         # Promotional discount coupon entity
│   │   ├── DiscountType.java                   # Enum: PERCENTAGE, FLAT
│   │   ├── FareBreakdown.java                  # Verifiable backend fare breakdown (subtotal, coupon, tax)
│   │   ├── Payment.java                        # Simulated payment transaction record
│   │   ├── PaymentMethod.java                  # Enum: UPI, CREDIT_CARD, DEBIT_CARD, NET_BANKING, WALLET
│   │   ├── PaymentStatus.java                  # Enum: SUCCESS, FAILED, CANCELLED
│   │   ├── BookingStatus.java                  # Enum: CONFIRMED, CANCELLED
│   │   ├── FlightStatus.java                   # Enum: SCHEDULED, DELAYED, CANCELLED
│   │   ├── User.java & Role.java               # User account entity & role enum (ADMIN, CUSTOMER)
│   │   └── RevenueReport.java                  # Analytical model for revenue & occupancy breakdown
│   │
│   ├── dao/
│   │   ├── AircraftModelDAO.java               # CRUD operations for aircraft fleet
│   │   ├── AirportDAO.java                     # CRUD operations for airport master registry
│   │   ├── FlightDAO.java                      # Advanced multi-factor flight query & CRUD
│   │   ├── BookingDAO.java                     # Atomic booking, tiered cancellation, atomic rescheduling
│   │   ├── CancellationDAO.java                # Cancellation audit log persistence
│   │   ├── ReschedulingDAO.java                # Rescheduling history persistence
│   │   ├── CouponDAO.java                      # Coupon validation and usage tracking
│   │   ├── PaymentDAO.java                     # Simulated payment transaction persistence
│   │   ├── UserDAO.java                        # Authentication & user profile queries
│   │   └── ReportDAO.java                      # Revenue aggregation & flight occupancy analytics
│   │
│   ├── service/
│   │   ├── AircraftModelService.java           # Aircraft fleet business rules & validation
│   │   ├── AirportService.java                 # Airport hub validation & route matching
│   │   ├── FlightService.java                  # Flight schedule validation & filtering
│   │   ├── BookingService.java                 # Transactional coordination of booking, cancel, reschedule
│   │   ├── CancellationPolicy.java             # Tiered time-based cancellation penalty calculation
│   │   ├── CouponService.java                  # Backend fare recalculation & coupon enforcement
│   │   ├── PaymentService.java                 # Simulated payment verification & bank decline simulator
│   │   ├── AuthService.java                    # Login verification & registration validation
│   │   └── ReportService.java                  # Financial and operational KPI report generator
│   │
│   ├── controller/
│   │   ├── LoginController.java                # Split hero sign-in & self-registration
│   │   ├── CustomerDashboardController.java    # redBus-style search, flight cards, My Bookings, rescheduling
│   │   ├── BookingDialogController.java        # 3-step wizard: Passengers & Coupon -> Payment -> E-Ticket
│   │   └── AdminDashboardController.java       # 8-tab enterprise administrative operations portal
│   │
│   └── util/
│       ├── DBConnection.java                   # Connection pooling, auto-migration, transaction helpers
│       ├── SessionManager.java                 # Authenticated user session manager
│       ├── PasswordUtils.java                  # Cryptographic salt generation & SHA-256 hashing
│       ├── PNRGenerator.java                   # 6-character unambiguous PNR generator
│       └── AlertUtils.java                     # Modern JavaFX dialog helpers
│
├── src/main/resources/
│   ├── com/airline/views/
│   │   ├── LoginView.fxml                      # Modern split-hero login & sign-up layout
│   │   ├── CustomerDashboardView.fxml          # Customer portal with search sidebar & card feed
│   │   ├── BookingDialogView.fxml              # 3-step modal wizard for reservation & payment
│   │   └── AdminDashboardView.fxml             # 8-tab enterprise administration dashboard
│   └── css/
│       └── styles.css                          # Custom CSS styling (Navy `#0F172A`, Blue `#2563EB`, cards, badges)
│
└── src/test/java/com/airline/                  # 65 Automated JUnit 5 & Mockito test cases (100% passing)
```

---

## 🚀 Setup & Execution Guide

### 1. Prerequisites
- **Java**: JDK 21 or higher installed (`java -version`).
- **MySQL**: MySQL Server 8.0+ running locally on port 3306.
- **Maven**: Included via embedded wrapper (`mvnw.cmd`).

### 2. Configure Database Credentials
Edit `db.properties` in the project root:
```properties
db.url=jdbc:mysql://localhost:3306/airline_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&createDatabaseIfNotExist=true
db.user=root
db.password=YOUR_MYSQL_PASSWORD
db.driver=com.mysql.cj.jdbc.Driver
```

### 3. Initialize or Migrate Database

- **If setting up from scratch**:
  Double-click `setup_db.bat` or run:
  ```cmd
  setup_db.bat
  ```
  *This automatically executes the base schema, base seed data, Version 2.0 schema migrations, and Version 2.0 fleet/airport/coupon seed data in sequential order.*

- **If upgrading an existing Version 1 database**:
  Double-click `upgrade_db_v2.bat` or run:
  ```cmd
  upgrade_db_v2.bat
  ```
  *(Note: The application also includes an automatic migration check on launch in `DBConnection`, ensuring all V2 columns and tables exist automatically without manual SQL execution).*

### 4. Running the Application

- **Option A (Maven JavaFX Plugin)**:
  ```cmd
  run.bat
  ```
  *or via command prompt:*
  ```cmd
  .\mvnw.cmd javafx:run
  ```

- **Option B (Standalone Shaded JAR)**:
  ```cmd
  run-jar.bat
  ```
  *or via command prompt:*
  ```cmd
  java -jar target/airline-reservation-system-1.0.0.jar
  ```

### 5. Running the Automated Test Suite
```cmd
.\mvnw.cmd test
```
Result: **65 tests passed, 0 failures, 0 errors, 100% success rate**.

---

## 👥 Demo Presentation Credentials

| Role | Username | Password | Accessible Features |
|---|---|---|---|
| **Administrator** | `admin` | `admin123` | Full 8-Tab Admin Portal (Flights, Fleet, Airports, Manifest, Cancellations, Rescheduling, Coupons, Payments, Reports) |
| **Customer** | `john_doe` | `customer123` | Flight Search with Aircraft Model, 3-Step Booking Wizard, Coupons, Simulated Payment, Rescheduling, Boarding Pass |
| **New Customer** | *(Self-register)* | *(Your choice)* | Register via "Create Account" tab on login screen |

---

## 🎤 5-Member Faculty Presentation Guide

When presenting this project to your college evaluators, divide the presentation among your 5 team members as follows:

```
+------------------------------------------------------------------------------------------+
|                                TEAM PRESENTATION WORKFLOW                                |
+------------------------------------------------------------------------------------------+
|  Member 1: Architecture, Database Design, Non-Destructive Migrations & ACID Transactions |
|  Member 2: Commercial Aircraft Fleet (Airbus & Boeing) & Airport IATA Hub Registry       |
|  Member 3: Multi-Factor Flight Search, redBus Card UI & Promotional Coupon System        |
|  Member 4: Simulated Payment Gateway, Client Validation & Boarding Pass E-Ticket         |
|  Member 5: Tiered Cancellation Engine, Atomic Rescheduling & Enterprise Admin Analytics   |
+------------------------------------------------------------------------------------------+
```

### Member 1: Database Architecture, Schema Migrations & ACID Integrity
- **Objective**: Explain system architecture, schema design, and transactional safety.
- **Key Code & Files to Walk Through**:
  - `sql/schema.sql` and `sql/migrations/v2_upgrade_schema.sql`.
  - `DBConnection.java`: Explain connection pooling, auto-migration on boot, and transactional helpers.
  - `PasswordUtils.java` & `AuthService.java`: Demonstrate salted SHA-256 hashing.
  - `BookingDAO.java`: Explain `conn.setAutoCommit(false)`, `SELECT ... FOR UPDATE` row locking to prevent race conditions and overbooking, and automatic rollback on failure.

### Member 2: Commercial Aircraft Fleet & Airport IATA Hub Registry
- **Objective**: Demonstrate aircraft model management and official IATA airport routing.
- **Key Code & Files to Walk Through**:
  - `AircraftModel.java`, `AircraftModelDAO.java`, `AircraftModelService.java`: Show pre-loaded Airbus (`A320`, `A350`, `A380`) and Boeing (`737 MAX`, `777-300ER`, `787-9`) fleet.
  - `Airport.java`, `AirportDAO.java`, `AirportService.java`: Show official 3-letter IATA codes (`DEL`, `BOM`, `BLR`, `HYD`, `DXB`, `LHR`).
  - Demonstrate Admin "Aircraft Fleet Catalog" tab and "Airports & IATA Hubs" tab where new models and hubs can be registered dynamically.

### Member 3: Flight Search Engine, Card Views & Coupon Discount System
- **Objective**: Present the customer search experience, visual cards, and backend fare recalculation.
- **Key Code & Files to Walk Through**:
  - `FlightFilterCriteria.java` & `FlightDAO.searchFlightsAdvanced`: Explain dynamic SQL construction matching multiple filters (aircraft manufacturer, model, price slider, departure/arrival windows).
  - `CustomerDashboardView.fxml` & `CustomerDashboardController.java`: Show responsive flight cards with badges, route arrows, and aircraft model pills.
  - `Coupon.java`, `CouponDAO.java`, `CouponService.java`: Explain backend discount calculation (`calculateFareBreakdown`) enforcing minimum spend, max discount caps, and single-use per customer.

### Member 4: Simulated Payment Gateway & Boarding Pass E-Ticket
- **Objective**: Demonstrate the 3-step reservation wizard, payment processing, and printable e-ticket.
- **Key Code & Files to Walk Through**:
  - `BookingDialogView.fxml` & `BookingDialogController.java`: Walk through the 3-step wizard (Passengers & Offers ➔ Simulated Payment ➔ Boarding Pass).
  - `PaymentService.java`: Explain the demo payment architecture supporting UPI, Credit/Debit Card, Net Banking, and Mobile Wallet with zero real money processing.
  - Demonstrate payment validation, atomic booking generation, and transaction receipt creation (`TXN-PAY-XXXXXX`).
  - Show the E-Ticket Boarding Pass and demonstrate the "Print / Save Boarding Pass" button exporting a formatted text ticket.

### Member 5: Tiered Cancellation, Atomic Rescheduling & Admin Analytics
- **Objective**: Demonstrate the business rules for cancellations, flight rescheduling, and enterprise reports.
- **Key Code & Files to Walk Through**:
  - `CancellationPolicy.java` & `CancellationDAO.java`: Walk through the time-based tiered refund policy (>48h: 90%, 24-48h: 75%, 6-24h: 50%, <6h: 0%).
  - `BookingService.rescheduleBooking`: Explain atomic rescheduling, fare difference calculation, and seat swap within a single ACID transaction.
  - `AdminDashboardController.java`: Showcase the "Cancellations & Rescheduling" audit tab, "All Reservations Manifest", and real-time KPI revenue analytics.

---

## 🏆 Summary of Version 2.0 Verification

- **Total Test Suite**: 65 automated tests covering all DAOs, services, utilities, and policies.
- **Test Result**: 100% Passed (0 Failures, 0 Errors).
- **Standalone Package**: `target/airline-reservation-system-1.0.0.jar` (shaded fat JAR verified).
- **Database Compatibility**: Verified on MySQL 8.0 with non-destructive incremental migrations and automatic H2 in-memory testing.
