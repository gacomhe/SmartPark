# 🚗 SmartPark Parking System API (Spring Boot)

A backend-only REST API for managing a smart parking system built using **Spring Boot** and **H2 in-memory database**.

It handles authentication, vehicle check-in/check-out, parking lot monitoring, and vehicle tracking.

---

## 👨‍💻 Author

**Jhon Mher Gaco**

---

## 📌 Features

- User authentication (login)
- Create and manage parking lots
- Register and manage vehicles
- Vehicle check-in and check-out
- Prevent parking when lot is full
- Ensure one vehicle = one active parking session
- View parking lot status
- View vehicles inside a parking lot
- In-memory H2 database for fast testing
- Backend-only REST API (no frontend)

---

## 🛠️ Tech Stack

- Java 17+
- Spring Boot
- Spring Web
- Spring Data JPA
- H2 Database (In-Memory)
- Maven

---

## ⚙️ Application Configuration

```properties
spring.application.name=smartpark

spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

🗄️ H2 Database Console

Access database:
    http://localhost:8080/h2-console
Credentials:
    JDBC URL: jdbc:h2:mem:testdb
    Username: sa
    Password: (empty)

🚀 BUILD / RUN / TEST GUIDE

🔧 1. Build the Project
    Make sure Maven is installed.
        
    mvn clean install

    This will:
        Download dependencies
        Compile the project
        Run tests (if any exist)
        Package the application

▶️ 2. Run the Application

    Option A: Maven
        mvn spring-boot:run
    Option B: IntelliJ IDEA
        Open project
        Wait for Maven sync
        Run SmartParkApplication.java

🧪 3. Run Tests

    Run all tests:
        mvn test
    Notes:
        Uses Spring Boot Test context
        Tests run with in-memory H2 database
        No external DB setup required

📡 API BASE URL

    http://localhost:8080
🔐 AUTH API

    Login
        POST /auth/login

    Example:
        http://localhost:8080/auth/login

🅿️ PARKING LOT APIs

    Get all parking lots
        GET /api/parking-lots
    Get lot status
        GET /api/parking-lots/{lotId}/status
            Example:
                http://localhost:8080/api/parking-lots/LOT-1/status
    Get vehicles in a lot
        GET /api/lots/{lotId}/vehicles
🚗 VEHICLE APIs

    Get all vehicles
        GET /api/vehicles
🚘 PARKING OPERATIONS

    Check-in vehicle
        POST /api/check-in?lotId=LOT-1&plate=XYZ-001
    Check-out vehicle
        POST /api/check-out?plate=XYZ-789
🧪 POSTMAN TESTING FLOW

    Login
        POST http://localhost:8080/auth/login
    Get parking lots
        GET http://localhost:8080/api/parking-lots
    Check-in vehicle
        POST http://localhost:8080/api/check-in?lotId=LOT-1&plate=XYZ-001
    Check-out vehicle
        POST http://localhost:8080/api/check-out?plate=XYZ-789
    Check lot status
        GET http://localhost:8080/api/parking-lots/LOT-1/status
💡 BUSINESS RULES

    Parking lot cannot exceed capacity
    One vehicle can only be parked in one lot
    Check-out removes active session
    Invalid operations return structured errors
❗ ERROR RESPONSE EXAMPLE

    {
    "success": false,
    "message": "Vehicle already parked",
    "timestamp": "2026-04-29T10:00:00"
    }