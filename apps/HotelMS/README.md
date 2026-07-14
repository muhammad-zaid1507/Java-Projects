# 🏨 Hotel Management System

A full-stack web application for managing hotel operations — bookings, customers, vendors, inventory, ledger, and reports.

## Overview

Built as a production-ready web app using **Spring Boot**, this system handles the complete hotel workflow: room bookings, customer management, vendor tracking, financial ledger, voucher generation, and reporting — all secured with Spring Security.

## Features

- 🔐 **Authentication** — Spring Security login with role-based access
- 📊 **Dashboard** — Overview of bookings, revenue, and key metrics
- 📅 **Booking Management** — Create, view, and manage room bookings
- 👤 **Customer Management** — Full customer records and history
- 🏪 **Vendor Management** — Vendor ledger and payment tracking
- 🛏️ **Room & Inventory** — Room types, purchases, and inventory control
- 📒 **Ledger** — Full transaction ledger per customer and vendor
- 🧾 **Vouchers** — Generate and track vouchers
- 📄 **Reports** — Financial and operational reports
- 🐳 **Docker** — Containerized deployment with Dockerfile

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java |
| Framework | Spring Boot |
| GUI | Thymeleaf (server-side templates) |
| Database | MySQL |
| ORM | Spring Data JPA / Hibernate |
| Security | Spring Security |
| Build | Maven |
| Deploy | Docker |

## Project Structure

```
HotelMS/
└── src/main/java/com/hotel/hms/
    ├── HmsApplication.java          # Spring Boot entry point
    ├── config/
    │   └── SecurityConfig.java      # Auth & role config
    ├── controller/                  # MVC Controllers
    │   ├── AuthController.java
    │   ├── DashboardController.java
    │   ├── BookingController.java
    │   ├── CustomerController.java
    │   ├── VendorController.java
    │   ├── InventoryController.java
    │   ├── LedgerController.java
    │   ├── VoucherController.java
    │   └── ReportController.java
    ├── entity/                      # JPA Entities
    │   ├── Booking.java
    │   ├── Customer.java
    │   ├── Vendor.java
    │   ├── RoomType.java
    │   ├── RoomPurchase.java
    │   ├── LedgerEntry.java
    │   └── User.java
    └── repository/                  # Spring Data Repositories
```

## Setup & Run

### Prerequisites
- Java 17+
- Maven
- MySQL 8.0+
- (Optional) Docker

### Steps

1. Clone the repo
2. Create a MySQL database and update `application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/hotel_ms
   spring.datasource.username=your_user
   spring.datasource.password=your_password
   ```
3. Import the SQL dump:
   ```bash
   mysql -u root -p hotel_ms < hotel_ms_dump.sql
   ```
4. Build and run:
   ```bash
   mvn spring-boot:run
   ```
5. Open: `http://localhost:8080`

### Docker
```bash
docker build -t hotel-ms .
docker run -p 8080:8080 hotel-ms
```

## Author

**Muhammad Zaid** — Cybersecurity Student & Software Developer @ UET Lahore  
[LinkedIn](https://www.linkedin.com/in/muhammad-zaid-066169318/) | [GitHub](https://github.com/muhammad-zaid1507)
