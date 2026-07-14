# ✈️ Khalid Travels & Tours — Accounts Management App

A full-stack desktop application built for a real travel agency to manage their day-to-day accounts, clients, tickets, and payments.

## Overview

This is a production-ready accounts management system developed for **Khalid Travels & Tours**. It replaces manual record-keeping with a clean, fast desktop GUI backed by a MySQL database.

## Features

- 🔐 **Login System** — Secure user authentication
- 📋 **Dashboard** — Overview of key financials
- 🧾 **Ledger Management** — Full transaction history per party
- 👥 **Party Management** — Add/view/manage clients and vendors
- 🎫 **Ticket Management** — Track airline/travel ticket sales
- 💳 **Payment Tracking** — Record and view incoming/outgoing payments
- ⚖️ **Balances View** — Real-time account balances per party

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java |
| GUI | JavaFX + FXML |
| Database | MySQL |
| Build Tool | Maven |
| Architecture | MVC (Model-View-Controller) |

## Project Structure

```
KhalidTravelsApp/
└── src/main/java/org/example/
    ├── MainApp.java              # JavaFX entry point
    ├── dao/                      # Database access layer
    │   ├── DatabaseConnection.java
    │   ├── LedgerDAO.java
    │   ├── PartyDAO.java
    │   ├── PaymentDAO.java
    │   ├── TicketDAO.java
    │   └── UserDAO.java
    ├── model/                    # Data models
    │   ├── LedgerEntry.java
    │   ├── Party.java
    │   ├── Payment.java
    │   ├── Ticket.java
    │   └── User.java
    ├── service/                  # Business logic
    │   ├── AuthService.java
    │   ├── PaymentService.java
    │   └── TicketService.java
    └── ui/                       # Controllers (JavaFX)
        ├── LoginController.java
        ├── DashboardController.java
        ├── LedgerController.java
        └── BalancesController.java
```

## Setup & Run

### Prerequisites
- Java 11+
- Maven
- MySQL 8.0+

### Steps

1. Clone the repo
2. Create a MySQL database and update credentials in `DatabaseConnection.java`
3. Build with Maven:
   ```bash
   mvn clean package
   ```
4. Run the JAR:
   ```bash
   java -jar target/KhalidTravelsApp-1.0-SNAPSHOT-shaded.jar
   ```

## Author

**Muhammad Zaid** — Cybersecurity Student & Software Developer @ UET Lahore  
[LinkedIn](https://www.linkedin.com/in/muhammad-zaid-066169318/) | [GitHub](https://github.com/muhammad-zaid1507)
