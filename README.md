# ✈ SKYBOOK — Airline Reservation & Operations Management System

A desktop airline reservation and fleet operations application built with **Java 21**, **JavaFX 21**, **FXML**, **CSS**, **MySQL 8.0**, **JDBC**, **Maven**, and **JUnit 5**.

> **Note:** Payment processing is **simulated** for academic demonstration — no real financial transactions occur.

---

## ✨ Key Features

### Customer Portal
- **Authentication & Registration** — Salted PBKDF2-HMAC-SHA256 password hashing (with legacy SHA-256 auto-upgrade).
- **Flight Search & Filters** — Search by origin/destination city or 3-letter IATA code (`DEL`, `BOM`, `BLR`, `HYD`, `LHR`, `JFK`, etc.), travel date, aircraft manufacturer (Airbus / Boeing), airline, time slot, and max fare, with one-click origin/destination swap.
- **Fluid Aviation UI** — Staggered card transitions, hover-lift micro-interactions, route timeline animations (`• ─── ✈ ─── •`), and `+1d` overnight arrival badges.
- **All Scheduled Flights Catalog** — Master table of upcoming flights with color-coded seat availability.
- **3-Step Booking Wizard** — Multi-passenger details, promotional coupon validation (`WELCOME10`, `FLY500`, `AIRLINE15`, `STUDENT20`, `TRAVEL1000`), simulated payment (UPI, Card, Net Banking, Wallet), and exportable `.txt` Boarding Pass / E-Ticket with unique PNR.
- **My Bookings & PNR Lookup** — View passenger manifests, reschedule to another flight on the same route (with automatic fare-difference calculation), or cancel with tiered refund rules.

### Administrator Portal
- **Flight Schedules & Fleet CRUD** — Create, edit, and delete flight schedules linked to aircraft models and IATA airports.
- **Aircraft Fleet & Airport Hubs** — Manage Airbus/Boeing aircraft models and official 3-letter IATA airport records.
- **Reservations, Cancellations & Rescheduling Audit** — Inspect all customer bookings, manifests, refund records, and rescheduling logs.
- **Promotional Coupons & Payment Audit** — Configure coupon campaigns and review simulated payment transaction logs.
- **Revenue & Occupancy Reports** — Real-time KPI summary cards and per-flight load analytics.

---

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Desktop UI | JavaFX 21 (`21.0.2`), FXML, JavaFX CSS |
| Database | MySQL 8.0+ (JDBC / MySQL Connector/J `8.3.0`) |
| Build Tool | Apache Maven (`mvnw.cmd` wrapper included) |
| Testing | JUnit 5 (`5.10.2`) & H2 In-Memory Database (`2.2.224`) |

---

## 📁 Project Structure

```text
Airline reservation system/
├── src/
│   ├── main/
│   │   ├── java/com/airline/
│   │   │   ├── controller/     # JavaFX FXML controllers (Login, Customer, Booking, Admin)
│   │   │   ├── dao/            # JDBC Data Access Objects with ACID transactions
│   │   │   ├── model/          # Domain entities and enums
│   │   │   ├── service/        # Business logic, fare/coupon/cancellation/payment services
│   │   │   ├── util/           # DBConnection, AnimationUtils, PasswordUtils, CurrencyUtils, PNRGenerator
│   │   │   ├── AppLauncher.java
│   │   │   └── MainApp.java
│   │   └── resources/
│   │       ├── com/airline/views/   # FXML layouts
│   │       └── css/styles.css       # JavaFX CSS theme
│   └── test/java/com/airline/       # 68 JUnit 5 unit, DAO, and FXML view tests
├── sql/
│   ├── schema.sql
│   ├── seed_data.sql
│   ├── update_schedules_nov2026.sql
│   └── migrations/
├── docs/
│   ├── architecture.md
│   ├── project_report.docx
│   └── project_report.pdf
├── db.properties.example
├── pom.xml
├── mvnw.cmd
├── setup_db.bat
├── upgrade_db_v2.bat
├── run.bat
└── run-jar.bat
```

---

## 🚀 Getting Started

### 1. Prerequisites
- **Java JDK 21+** (`java -version`)
- **MySQL Server 8.0+** running on `localhost:3306`

### 2. Configure Database
Copy `db.properties.example` to `db.properties` in the project root and set your MySQL credentials:

```properties
db.url=jdbc:mysql://localhost:3306/airline_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8
db.user=root
db.password=YOUR_MYSQL_PASSWORD
db.driver=com.mysql.cj.jdbc.Driver
```

> `db.properties` is listed in `.gitignore` so local credentials are never committed to GitHub.

### 3. Initialize the Database (Optional)
The app automatically creates tables and seeds sample data on first launch. You can also initialize manually:

```cmd
setup_db.bat
```

### 4. Run the Application

```powershell
.\mvnw.cmd javafx:run
```

Or double-click `run.bat`.

### 5. Run Automated Tests

```powershell
.\mvnw.cmd test
```

- **Test Suite**: 68 JUnit 5 tests (DAO transactions, services, utilities, and JavaFX FXML view loading) — **0 failures, 0 errors**.

---

## 👤 Demo Accounts & Coupons

| Role | Username | Password |
|---|---|---|
| **Customer** | `john_doe` | `customer123` |
| **Administrator** | `admin` | `admin123` |

**Sample Promo Codes:** `WELCOME10`, `FLY500`, `AIRLINE15`, `STUDENT20`, `TRAVEL1000`
