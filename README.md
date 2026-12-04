# Vanguard MedLogix - Contract & Delay Penalty Portal (Version 1.0)

MindMatrix Industry Simulation, **Track A**. A small ERP for the Operations Head:
import delivery logs, flag late deliveries, apply a flat **5% penalty** to that delivery's payout,
and see net payable per vendor. No login or sign-up - the app opens straight on the dashboard.

**Stack:** Java 17 + Spring Boot (REST API, JPA), MySQL 8 for storage, and React (Vite).

## Run it

You need: JDK 17+, Maven 3.9+, Node.js 18+, and a running **MySQL 8** server.

**1. Start MySQL.** Install it locally, or run it in Docker:
```bash
docker run --name medlogix-mysql -e MYSQL_ROOT_PASSWORD=your-password -p 3306:3306 -d mysql:8
```
The app creates the `medlogix` database on first start (see `database/setup.sql` for an explicit setup script).

**2. Tell the app your MySQL login** (never commit it):
```bash
# macOS / Linux
export DB_USERNAME=root
export DB_PASSWORD=your-password
# Windows PowerShell
$env:DB_USERNAME="root"; $env:DB_PASSWORD="your-password"
```

**3. Run both parts:**
```bash
# Terminal 1 - backend (http://localhost:8080)
cd backend
mvn spring-boot:run

# Terminal 2 - frontend (http://localhost:5173)
cd frontend
npm install
npm run dev
```

Open http://localhost:5173 and use **Import Deliveries -> Load sample data**.

Run backend tests: `cd backend && mvn test` (uses a separate `medlogix_test` schema in the same MySQL server).

## Business rules
- A delivery is **delayed** if actual arrival is after `scheduledAt + slaMinutes`. Arriving exactly on the deadline is on time.
- Delayed deliveries lose **5%** of their payout (rounded to 2 decimals). `net = payout - penalty`.
- **Missing arrival time** -> stored as *Pending*, no penalty until an arrival time is recorded.
- **Rejected (never crashes):** duplicate delivery ID, missing/invalid scheduled time, negative or invalid payout.
  Rejected rows are listed on the *Rejected Records* page.
- Every calculation is written to the *Audit Trail*. Data lives in MySQL and survives restarts
  (run `DROP DATABASE medlogix;` to reset).

## CSV format
`deliveryId,vendorName,contractName,scheduledAt,actualAt,slaMinutes,payout` - times like `2026-11-02T09:00`.
Simple CSV only (no commas inside values). JSON uploads use the same field names as an array of objects.
See `sample-data/deliveries_sample.csv`.

## API
| Method | Path | Purpose |
|---|---|---|
| GET | `/api/deliveries` | All deliveries |
| POST | `/api/deliveries` | Add one delivery |
| POST | `/api/deliveries/import` | Upload CSV/JSON (multipart `file`) |
| POST | `/api/deliveries/import-sample` | Load bundled demo data |
| PATCH | `/api/deliveries/{id}/actual` | Record arrival time of a pending delivery |
| GET | `/api/reports/summary` | Dashboard totals |
| GET | `/api/reports/vendors` | Vendor payout statements |
| GET | `/api/audit` | Audit trail |
| GET | `/api/rejected` | Rejected records |

Design notes and trade-offs: see [TECH_CHOICES.md](TECH_CHOICES.md).
