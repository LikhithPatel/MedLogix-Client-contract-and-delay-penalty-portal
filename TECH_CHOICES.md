# Why I Chose This - Vanguard MedLogix Portal (Track A)

**Stack:** Java (Spring Boot), React, MySQL.

## (a) Why this database / storage format
I store everything in **MySQL**, accessed through Spring Data JPA.

- **The data is structured and relational.** Deliveries, vendors, audit entries and rejected rows have fixed fields, so tables fit better than loose documents.
- **Duplicates are blocked by the database itself.** `delivery_id` has a UNIQUE constraint, so a duplicate cannot slip in even if the code has a bug or two uploads race each other.
- **Money is exact.** Amounts are `DECIMAL(14,2)` in MySQL and `BigDecimal` in Java, never `double`, so a 5% penalty never drifts by a paisa.
- **Data survives restarts and can be shared.** The client's team and the app can use one real database server, and every calculation stays on disk.

## (b) One alternative I considered and skipped
**MongoDB.** It is flexible, but this data has a fixed shape and the key rules (no duplicate IDs, exact money, totals per vendor) are exactly what a relational database with constraints and `GROUP BY` does best. Using MongoDB would mean writing duplicate protection and totals in code instead of letting the database guarantee them.

## (c) What breaks if daily data grows 10x
- **Reports load every delivery into memory** and add them up in Java. At 10x this becomes slow. Fix: SQL `GROUP BY` totals computed inside MySQL.
- **The Deliveries page returns all rows at once.** Fix: pagination plus search and date filters.
- **Imports check duplicates one row at a time** (one query per row). Fix: batch inserts and one pre-check for all IDs.
- **No indexes beyond the unique key.** Fix: add indexes on `vendor_name` and `scheduled_at` for the reports and filters.

MySQL itself handles 10x easily; the weak points are in my code, and I would fix them in Version 2 in the order above.
