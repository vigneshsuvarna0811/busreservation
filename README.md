# Bus Ticket Reservation System

A complete Java desktop application built using **Java Swing** for the frontend UI, **JDBC** for persistence, and **MySQL** for data storage. The application is structured as a standard Maven project following clear package separation and proper OOP principles.

## Features
1. **View Buses**: Displays all available buses, routes, schedules, seat counts, and fares.
2. **Reserve Seat**: Offers interactive dropdown bus selection, inputs for passenger details, validation of seats, and transactional ticket generation.
3. **Cancel Reservation**: Search ticket IDs, view booking summaries, cancel bookings, and restore seat counts atomically.
4. **Search Bookings**: Retrieve full reservation history using either Ticket ID (exact) or Passenger Name (partial case-insensitive).

---

## Architectural Package Structure
- `com.busreservation` - Application entry point.
- `com.busreservation.model` - Core object models (`Person`, `Passenger`, `Bus`, `Booking`).
- `com.busreservation.dao` - Data Access Objects separating SQL persistence queries from business code.
- `com.busreservation.service` - Transaction management, custom exceptions, validation checks, and business rules.
- `com.busreservation.ui` - Custom Swing dashboard panels, layouts, and input verification handling.
- `com.busreservation.exception` - Custom Exception definitions (`SeatNotAvailableException`, `InvalidBookingException`, `BusNotFoundException`).
- `com.busreservation.util` - Database connection singleton utility.

---

## Prerequisites
- **JDK**: Java Development Kit 17 or higher (tested on openjdk-25).
- **MySQL Server**: Standard local instance.
- **Maven**: (Optional) For automated dependency resolution and build execution.

---

## Configuration & Setup

### 1. Database Setup
1. Open your MySQL Command Line or Workbench client.
2. Run the database script [schema.sql](file:///c:/Users/vignesh%20suvarna/.antigravity/bus-ticket-reservation/schema.sql) to initialize the `bus_reservation` schema, tables, foreign keys, and seed sample data:
   ```sql
   SOURCE c:/Users/vignesh suvarna/.antigravity/bus-ticket-reservation/schema.sql;
   ```
   *Alternatively, copy and paste the contents of `schema.sql` directly into your MySQL command prompt/query editor.*

### 2. Configure Database Credentials
Modify the [db.properties](file:///c:/Users/vignesh%20suvarna/.antigravity/bus-ticket-reservation/src/main/resources/db.properties) configuration file if your MySQL setup has a different username, password, or port:
```properties
db.url=jdbc:mysql://localhost:3306/bus_reservation?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=root
db.password=password
```

---

## Build & Run Instructions

### Option 1: Using Maven (Recommended)
If you have Maven installed, navigate to the project directory in your terminal and execute:

1. **Compile the application:**
   ```bash
   mvn clean compile
   ```
2. **Run the application:**
   ```bash
   mvn exec:java
   ```

### Option 2: Command Line Compilation (Without Maven)
If Maven is not installed globally, you can compile and run using the standard compiler tools from the project directory.

1. **Download the MySQL JDBC Connector JAR:**
   The JDBC driver is needed on your runtime classpath. Download `mysql-connector-j-9.0.0.jar` (or compile with the maven local cache once).
   
2. **Compile manually:**
   We can use the `javac` command to compile all Java source files from the project directory:
   ```powershell
   # Compile all sources into an output directory
   mkdir bin
   javac -d bin -cp "mysql-connector-j-9.0.0.jar" src/main/java/com/busreservation/model/*.java src/main/java/com/busreservation/exception/*.java src/main/java/com/busreservation/util/*.java src/main/java/com/busreservation/dao/*.java src/main/java/com/busreservation/service/*.java src/main/java/com/busreservation/ui/*.java src/main/java/com/busreservation/Main.java
   
   # Copy resources into the bin folder
   cp src/main/resources/db.properties bin/
   ```

3. **Run manually:**
   ```powershell
   java -cp "bin;mysql-connector-j-9.0.0.jar" com.busreservation.Main
   ```
