# StockSync – Inventory Reconciliation & Order Management

A Java Spring Boot and PostgreSQL proof-of-concept for reconciling messy legacy inventory data and safely processing orders when stock is limited.

## The Problem

A hardware supplier maintains product records in legacy desktop software and Excel files. Duplicate SKUs, missing identifiers, inconsistent quantity formats and stale inventory can cause reconciliation errors and stock-out cancellations.

StockSync demonstrates a controlled CSV import process, exception tracking and atomic stock deduction through a REST API.

## Technology Stack

- Java 21
- Spring Boot
- Spring Data JPA / Hibernate
- PostgreSQL 17
- Maven Wrapper
- JUnit 5
- React and Vite
- PowerShell and Python for test-data generation

## Features

### 1. Inventory Reconciliation

- Generates a synthetic CSV containing 500 inventory rows.
- Identifies missing SKUs and invalid quantities.
- Normalizes supported quantity formats such as `10 pcs`.
- Detects duplicate SKUs and merges matching product records.
- Rejects conflicting or invalid records.
- Stores an import batch and exactly one final outcome for every source row.
- Records rejected rows as inventory exceptions.

### 2. Order Processing

- Accepts order events through a REST endpoint.
- Validates order references, SKUs and requested quantities.
- Deducts stock using a conditional atomic SQL update.
- Prevents stock from becoming negative through concurrent requests.
- Returns HTTP 409 Conflict when sufficient stock is unavailable.

### 3. Warehouse Exception Handling

The frontline warehouse guide is available at `docs/warehouse-guide.md`.

It explains how staff should investigate missing SKUs, invalid quantities, duplicate conflicts and insufficient-stock alerts, and when to escalate an issue.

## Reconciliation Results

The generated synthetic test file contained exactly 500 inventory rows.

| Final outcome | Rows |
|---|---:|
| Imported unchanged | 9 |
| Corrected and imported | 1 |
| Merged | 330 |
| Rejected | 160 |
| **Total** | **500** |

Verification:
- Every source row has exactly one final outcome.
- All 330 merged rows link to a surviving SKU.
- Rejected rows are retained as inventory exceptions.

These results are from synthetic test data, not live supplier data.

## Project Structure

```text
StockSync/
├── src/
│   ├── main/
│   │   ├── java/com/stocksync/
│   │   │   ├── controller/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       └── application-example.properties
│   └── test/
│       └── java/com/stocksync/
│           └── InventoryConcurrencyTest.java
├── frontend/
│   ├── src/
│   └── package.json
├── scripts/
│   └── generate_inventory.py
├── sql/
│   └── verification.sql
├── docs/
│   └── warehouse-guide.md
├── inventory_messy.csv
├── StockSync_Pilot_Pack.pdf
├── test-concurrency.ps1
├── .gitignore
├── README.md
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## Setup and Execution

### Prerequisites

- Java 21
- PostgreSQL 17
- Node.js and npm (for the frontend)
- Windows PowerShell or a compatible terminal

### 1. Create the PostgreSQL Database

```sql
CREATE DATABASE stocksync_db;
```

### 2. Configure Database Credentials

From the project root, create your local configuration file:

```powershell
Copy-Item src\main\resources\application-example.properties src\main\resources\application.properties
```

Edit `src/main/resources/application.properties` and enter your local PostgreSQL credentials.

Do not commit database passwords or other secrets. The local `application.properties` file is excluded through `.gitignore`.

### 3. Run the Backend

From the project root:

```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd spring-boot:run
```

The backend runs at:

`http://localhost:8080`

### 4. Run the Frontend

Open another terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open the Vite URL displayed in the terminal, normally:

`http://localhost:5173`

### 5. Generate the Sample Inventory

From the project root:

```powershell
python scripts/generate_inventory.py
```

This generates the 500-row synthetic inventory CSV.

### 6. Import the CSV

Send a POST request to `/api/import` with the local CSV path.

Example request body:

```json
{
  "filePath": "C:\\path\\to\\StockSync\\inventory_messy.csv"
}
```

**Important:** The import process does not prevent repeated batch imports. Use a fresh or reset database when reproducing the initial 500-row results. Do not repeatedly import the same file into an existing database, as this can change inventory quantities and reconciliation counts.

## API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/import` | Import and reconcile a CSV file |
| GET | `/api/products` | List products |
| GET | `/api/products/{sku}` | Retrieve a product by SKU |
| POST | `/api/orders` | Process an order |

Example order request:

```json
{
  "orderReference": "ORDER-1001",
  "sku": "SKU1001",
  "quantity": 1
}
```

A successful order is confirmed and deducts available stock. An order that cannot be fulfilled returns HTTP 409 Conflict.

## Concurrency Protection

Stock deduction uses a conditional database update:

```sql
UPDATE products
SET quantity = quantity - :requested,
    available_quantity = available_quantity - :requested
WHERE sku = :sku
  AND available_quantity >= :requested;
```

The application checks the affected-row count. If no row is updated, the order is not confirmed.

The concurrency test creates a product with one available unit and submits two simultaneous order requests. It verifies that exactly one succeeds and the remaining stock is zero.

### Run the Automated Tests

From the project root:

```powershell
.\mvnw.cmd test
```

### Run the PowerShell Concurrency Demonstration

```powershell
.\test-concurrency.ps1
```

## SQL Verification

The SQL verification queries are available in:

`sql/verification.sql`

They can be used to inspect:
- Import outcome counts.
- Total source rows.
- Import batch summaries.
- Product quantities.
- Customer order statuses.
- Open inventory exceptions.

## Engineering & AI Log

### 1. Tools Used

- **ChatGPT:** Design discussion, code scaffolding, debugging assistance, test planning and documentation drafting.
- **Java 21 and Spring Boot:** Backend implementation.
- **PostgreSQL:** Persistent inventory, import and order records.
- **Maven Wrapper and JUnit 5:** Build and automated testing.
- **Python:** Synthetic inventory dataset generation.
- **PowerShell:** API requests, database workflow support and concurrency demonstration.
- **React and Vite:** Inventory dashboard and frontend.

### 2. Actual AI Contributions

AI assistance was used to help structure entities, repositories, service-layer logic, REST controllers, validation flows, the SQL stock-deduction approach, test scenarios and documentation.

Generated code was reviewed and adjusted during implementation. The application was compiled, run locally and checked through database queries, API requests and automated tests.

### 3. Rejected Implementation Approach

**Illustrative unsafe read-then-write pattern:**

```java
Product product = repository.findBySku(sku).orElseThrow();

if (product.getAvailableQuantity() >= requested) {
    product.setAvailableQuantity(
        product.getAvailableQuantity() - requested
    );
    repository.save(product);
}
```

This pattern was rejected because two simultaneous requests can read the same available quantity before either update is committed. Both requests may believe the last unit is available.

StockSync instead uses a conditional atomic SQL update and checks the affected-row count. This makes the stock check and deduction one database operation, preventing both competing orders from claiming the same final unit.

This snippet illustrates the rejected implementation pattern rather than claiming it was copied into the final application.

### 4. Design Decision and Alternative Considered

**Chosen:** Conditional atomic SQL stock deduction.

**Alternative considered:** Read the current quantity into application memory, check whether enough stock exists, and then update it.

The alternative can create a race condition when multiple orders arrive simultaneously. The conditional database update protects the stock invariant at the database level.

### 5. Hardest Bug and Test Evidence

The hardest case was handling two simultaneous orders attempting to purchase the last available unit.

**Expected result:**
- One order confirmed.
- One order rejected.
- Zero remaining stock.

**Observed result:**
- One concurrent request succeeded.
- The competing request returned HTTP 409 Conflict.
- The remaining stock was zero.

The automated JUnit concurrency test independently verifies that exactly one of two simultaneous requests succeeds against PostgreSQL.

## Known Limitations and Next Improvements

- The current CSV reader is designed for the generated simple CSV sample. Production use needs a robust CSV parser that handles quoted fields and embedded delimiters.
- The import endpoint currently accepts a local file path. Production use should use a controlled file-upload process with access restrictions.
- Duplicate merging and master-data corrections should require configurable business approval.
- The prototype does not yet connect to a real supplier ERP or legacy desktop application.
- Production deployment would require authentication, authorization, audit controls, monitoring, backups and a rollback procedure.

## Pilot Proposal

The accompanying `StockSync_Pilot_Pack.pdf` describes the proposed workflow, reconciliation results, pilot metric and warehouse frontline guide.

The proposed metric is stock-out cancellations per 100 accepted orders. The example baseline is explicitly assumed and must be replaced with measured supplier data before the pilot.

The proposed 30-day target is at least an 80% reduction in stock-out cancellations.

## Disclaimer

StockSync is a proof-of-concept built using synthetic inventory data for an engineering assignment. It is not a production-ready inventory platform.
