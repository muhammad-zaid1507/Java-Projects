# 📦 Inventory Management System

A desktop application for managing products, categories, suppliers, sales, and purchases — with a dashboard featuring live sales charts.

## Overview

Built with **Java Swing + MySQL**, this system gives small businesses a clean GUI to track their full inventory lifecycle: from supplier purchases to customer sales, with real-time balance and reporting.

## Features

- 🔐 **Login System** — Secure authentication with password hashing
- 📊 **Dashboard** — Live sales chart (JFreeChart) + summary stats
- 📦 **Product Management** — Add, edit, delete products with categories
- 🏷️ **Category Management** — Organize products by category
- 🚚 **Supplier Management** — Track suppliers and their products
- 🛒 **Purchase Tracking** — Record stock purchases from suppliers
- 💰 **Sales Tracking** — Log sales with automatic stock deduction
- 📁 **File Export** — Export data to files
- 🎨 **Custom Theme** — Styled UI with consistent color scheme

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java |
| GUI | Java Swing |
| Database | MySQL |
| Charts | SalesChartPanel (custom) |
| Build | Maven |
| Architecture | DAO pattern (MVC) |

## Project Structure

```
InventoryManagementSystem/
└── src/main/java/inventorymanagementsystem/
    ├── Main.java               # Entry point
    ├── LoginFrame.java         # Authentication UI
    ├── DashboardFrame.java     # Main dashboard + charts
    ├── Product.java / ProductDAO.java
    ├── Category.java / CategoryDAO.java
    ├── Supplier.java / SupplierDAO.java
    ├── Sale.java / SaleDAO.java
    ├── Purchase.java / PurchaseDAO.java
    ├── User.java / UserDAO.java
    ├── DatabaseConnection.java # MySQL connection
    ├── SalesChartPanel.java    # Chart rendering
    ├── FileHandler.java        # File export
    ├── PasswordUtil.java       # Password hashing
    └── Theme.java              # UI theme constants
```

## Setup & Run

### Prerequisites
- Java 11+
- Maven
- MySQL 8.0+

### Steps

1. Clone the repo
2. Create a MySQL database and update `DatabaseConnection.java` with your credentials
3. Build:
   ```bash
   mvn clean package
   ```
4. Run the JAR:
   ```bash
   java -jar target/InventoryManagementSystem-1.0-SNAPSHOT.jar
   ```

## Author

**Muhammad Zaid** — Cybersecurity Student & Software Developer @ UET Lahore  
[LinkedIn](https://www.linkedin.com/in/muhammad-zaid-066169318/) | [GitHub](https://github.com/muhammad-zaid1507)
