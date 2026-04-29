# ✈ Flight Reservation System
### Java + JDBC + MySQL | Console-Based Application

---

## 📁 Project Structure

```
FlightReservationSystem/
├── database/
│   └── schema.sql                    ← Run this first in MySQL
├── src/
│   └── com/flight/
│       ├── main/
│       │   └── FlightReservationApp.java    ← Entry point
│       ├── model/
│       │   ├── User.java
│       │   ├── Flight.java
│       │   └── Booking.java
│       ├── dao/
│       │   ├── UserDAO.java
│       │   ├── FlightDAO.java
│       │   └── BookingDAO.java
│       ├── service/
│       │   ├── UserService.java
│       │   ├── FlightService.java
│       │   └── BookingService.java
│       └── util/
│           ├── DBConnection.java
│           └── ConsoleHelper.java
└── README.md
```

---

## ⚙️ Prerequisites

| Tool          | Version    |
|---------------|------------|
| Java (JDK)    | 17+        |
| MySQL Server  | 8.0+       |
| MySQL Connector/J | 8.x   |

---

## 🚀 Setup Instructions

### Step 1 — Database Setup
```sql
-- Open MySQL Workbench or terminal and run:
source /path/to/FlightReservationSystem/database/schema.sql;
```
This creates the `flight_reservation_db` database with all tables and sample data.

### Step 2 — Configure DB Credentials
Edit `src/com/flight/util/DBConnection.java`:
```java
private static final String URL      = "jdbc:mysql://localhost:3306/flight_reservation_db?useSSL=false&serverTimezone=UTC";
private static final String USER     = "root";
private static final String PASSWORD = "your_mysql_password_here";
```

### Step 3 — Add MySQL Connector/J
Download from: https://dev.mysql.com/downloads/connector/j/

**IntelliJ IDEA:**
- File → Project Structure → Libraries → + → Add JAR
- Select `mysql-connector-java-x.x.x.jar`

**Eclipse:**
- Right-click project → Build Path → Add External Archives
- Select `mysql-connector-java-x.x.x.jar`

**Command Line:**
```bash
javac -cp .;mysql-connector-java-8.x.x.jar -d out -sourcepath src src/com/flight/main/FlightReservationApp.java
java  -cp out;mysql-connector-java-8.x.x.jar com.flight.main.FlightReservationApp
```
*(Use `:` instead of `;` on Linux/macOS)*

---

## 🔑 Default Admin Credentials
```
Email    : admin@flightreserve.com
Password : admin123
```

---

## 📋 Features

### User Module
- Register a new account
- Login with email/password
- View all scheduled flights
- Search flights by source, destination, and date

### Booking Module
- Select flight and book ticket
- Auto-assigned seat number
- Generate unique Booking ID
- View all your bookings
- View detailed booking receipt

### Cancellation Module
- Cancel a confirmed booking
- 75% refund calculation
- Seat availability auto-updated

### Admin Module
- Add new flights to the system
- Update flight price, status, airline
- Cancel/delete flights (soft delete)
- View all bookings with total revenue report

---

## 🗄️ Database Tables

### users
| Column     | Type         | Notes              |
|------------|--------------|--------------------|
| user_id    | INT (PK, AI) |                    |
| name       | VARCHAR(100) |                    |
| email      | VARCHAR(100) | UNIQUE             |
| password   | VARCHAR(255) |                    |
| phone      | VARCHAR(15)  |                    |
| created_at | TIMESTAMP    | Default: NOW()     |

### flights
| Column          | Type          | Notes                         |
|-----------------|---------------|-------------------------------|
| flight_id       | INT (PK, AI)  |                               |
| flight_number   | VARCHAR(20)   | UNIQUE (e.g. AI-101)          |
| airline         | VARCHAR(100)  |                               |
| source          | VARCHAR(100)  |                               |
| destination     | VARCHAR(100)  |                               |
| departure_time  | DATETIME      |                               |
| arrival_time    | DATETIME      |                               |
| total_seats     | INT           |                               |
| seats_available | INT           |                               |
| price           | DECIMAL(10,2) |                               |
| flight_class    | ENUM          | Economy / Business / First    |
| status          | ENUM          | Scheduled / Delayed / Cancelled |

### bookings
| Column         | Type          | Notes                      |
|----------------|---------------|----------------------------|
| booking_id     | VARCHAR(20)   | PK, generated              |
| user_id        | INT (FK)      | → users.user_id            |
| flight_id      | INT (FK)      | → flights.flight_id        |
| passenger_name | VARCHAR(100)  |                            |
| seat_no        | VARCHAR(10)   | Auto-assigned              |
| flight_class   | ENUM          |                            |
| booking_date   | TIMESTAMP     | Default: NOW()             |
| status         | ENUM          | Confirmed / Cancelled      |
| amount_paid    | DECIMAL(10,2) |                            |

---

## 🔮 Future Enhancements
- GUI with JavaFX or Swing
- Password hashing (BCrypt)
- Role-based access control (roles column)
- Online payment gateway integration
- Email confirmation via JavaMail
- Spring Boot REST API conversion
- React/Angular frontend
