# ✈️ Travel Pro — Multi-Tenant Travel Agency SaaS

A full-stack SaaS platform for travel agencies. Each agency gets their own isolated workspace to manage customers, bookings (tickets, visas, hotels), payments, ledger, and reports — with a React frontend and Spring Boot REST API backend.

## Overview

Travel Pro is a **production-grade SaaS application** built with a modern tech stack. It supports multiple tenants (agencies) on a single deployment, with full data isolation per tenant, JWT-based authentication, role-based access control, and a platform admin panel to manage all tenants.

## Features

### Agency (Tenant) Side
- 🔐 **JWT Authentication** — Secure login/register with token-based auth
- 👥 **Customer Management** — Full customer records and history
- 📅 **Booking Management** — Tickets, Visas, Hotel Bookings with status tracking
- 💳 **Payment Tracking** — Inbound/outbound payments, multiple payment methods
- 📒 **Ledger System** — Double-entry ledger with account balances per customer/supplier
- 🚚 **Supplier Management** — Track travel suppliers
- 👨‍💼 **Team Management** — Multi-user with role-based permissions
- 📊 **Dashboard** — Revenue summary, charts (Recharts), KPIs
- 📄 **Reports** — Profit & loss, monthly sales, service-type breakdown
- 📥 **Export** — Excel (Apache POI) and PDF (OpenPDF) export
- 🧾 **Voucher PDF** — Auto-generate booking vouchers

### Platform Admin Side
- 🏢 **Tenant Management** — View, activate/suspend all agencies
- 🔑 **Separate Admin Auth** — Platform-level login isolated from tenants

## Tech Stack

### Backend
| | |
|---|---|
| Language | Java |
| Framework | Spring Boot |
| Security | Spring Security + JWT (jjwt) |
| Database | MySQL + Spring Data JPA |
| Migrations | Flyway |
| PDF Export | OpenPDF |
| Excel Export | Apache POI |
| Build | Maven |
| Multi-tenancy | Tenant context per request |

### Frontend
| | |
|---|---|
| Framework | React 18 |
| Routing | React Router v6 |
| State | Context API |
| Charts | Recharts |
| HTTP | Axios |
| Build | Vite |

## Project Structure

```
travelagencysaas/
├── backend/
│   └── src/main/java/com/travelpro/
│       ├── auth/           # JWT login/register
│       ├── booking/        # Tickets, Visas, Hotels + Voucher PDF
│       ├── customer/       # Customer CRUD
│       ├── payment/        # Payments in/out
│       ├── ledger/         # Double-entry ledger + balances
│       ├── supplier/       # Supplier management
│       ├── report/         # Dashboard, P&L, Excel/PDF export
│       ├── user/           # Team + role management
│       ├── tenant/         # Multi-tenancy context
│       ├── platform/       # Super-admin: manage all tenants
│       └── security/       # JWT filter, config, handlers
└── frontend/
    └── src/
        ├── pages/          # Dashboard, Bookings, Customers, Ledger, Reports...
        ├── pages/admin/    # Platform admin panel
        ├── auth/           # Auth context + role guards
        ├── api/            # Axios clients (tenant + admin)
        └── components/     # Layout, Modal, RoleGuard
```

## Setup & Run

### Prerequisites
- Java 17+
- Node.js 18+
- MySQL 8.0+
- Maven

### Backend
```bash
cd backend
# Update src/main/resources/application.properties with your DB credentials
mvn spring-boot:run
# Runs on http://localhost:8080
```

### Frontend
```bash
cd frontend
npm install
npm run dev
# Runs on http://localhost:5173
```

## Author

**Muhammad Zaid** — Cybersecurity Student & Software Developer @ UET Lahore  
Open to freelance/client projects  
[LinkedIn](https://www.linkedin.com/in/muhammad-zaid-066169318/) | [GitHub](https://github.com/muhammad-zaid1507)
