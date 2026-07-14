# TravelPro — Travel Agency Management System (SaaS)

A multi-tenant, web-based platform sold to many travel agencies. One deployment serves
all agencies; every record is isolated by `tenant_id`.

## Modules (roadmap)
1. **Auth & Tenants** ✅ (register agency + owner, login, JWT, roles)
2. **Customers (CRM)** ✅ (create/list/search/update/soft-delete)
3. **Suppliers/Vendors** ⏳
4. **Services**: Ticketing, Visa, Hotel Vouchers ⏳
5. **Ledgers & Accounting** (customer + supplier ledgers, double-entry) ⏳
6. **Invoicing & Payments** ⏳
7. **Reports**: monthly sales, profit/loss, outstanding ⏳
8. **Super-admin** (manage agency subscriptions) ⏳

## Tech stack
- **Backend:** Spring Boot 3.3 (Java 21), Spring Security + JWT, Spring Data JPA
- **Database:** MySQL 8 (schema managed by Flyway migrations)
- **Frontend:** React SPA (to be added) talking to the REST API
- **Multi-tenancy:** shared database, `tenant_id` column on every business table

## Design principles
- Every service (ticket/visa/hotel) records `cost_price` and `sale_price`.
  **Profit = sale − cost** — this drives the profit/loss report.
- Multi-currency: each money amount stores `amount + currency + exchange_rate`;
  reports roll up into the agency's base currency.
- Ledgers use debit/credit rows so balances are always auditable.

## Running the backend
Requires MySQL running and a `travelpro` database (auto-created on first boot).

```bash
# from backend/
set DB_USER=root
set DB_PASS=<your-mysql-password>
mvn spring-boot:run
```

Or open `backend/` in IntelliJ IDEA and run `TravelProApplication` (IntelliJ has the
bundled JDK 21 + Maven). Set `DB_PASS` in the run configuration's environment variables.

### Smoke test (after boot)
```bash
# health
curl http://localhost:8080/api/ping

# register an agency
curl -X POST http://localhost:8080/api/auth/register -H "Content-Type: application/json" ^
  -d "{\"agencyName\":\"Skyline Travels\",\"ownerFullName\":\"Ali\",\"email\":\"ali@skyline.com\",\"password\":\"secret123\",\"baseCurrency\":\"PKR\"}"

# use the returned token
curl http://localhost:8080/api/me -H "Authorization: Bearer <token>"
```

## Key config (`application.yml`)
- `DB_URL`, `DB_USER`, `DB_PASS` — database connection (env overrides)
- `JWT_SECRET` — **must change in production** (min 32 chars)
- `BASE_CURRENCY` — platform default reporting currency
