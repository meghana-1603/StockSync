\# StockSync – Inventory Reconciliation \& Order Management



A Java Spring Boot and PostgreSQL proof-of-concept for reconciling messy legacy inventory data and safely processing orders when stock is limited.



\## The problem



A hardware supplier maintains product records in legacy desktop software and Excel files. Duplicate SKUs, missing identifiers, inconsistent quantity formats and stale inventory can cause reconciliation errors and stock-out cancellations.



StockSync demonstrates a controlled CSV import process, exception tracking and atomic stock deduction through a REST API.



\## Technology stack



\- Java 21

\- Spring Boot

\- Spring Data JPA / Hibernate

\- PostgreSQL 17

\- Maven Wrapper

\- JUnit 5

\- PowerShell and Python for test-data generation



\## Features



\### 1. Inventory reconciliation



\- Generates a synthetic CSV containing 500 inventory rows.

\- Identifies missing SKUs and invalid quantities.

\- Normalizes supported quantity formats such as `10 pcs`.

\- Detects duplicate SKUs and merges matching product records.

\- Rejects conflicting or invalid records.

\- Stores an import batch and one final outcome for every source row.

\- Records rejected rows as inventory exceptions.



\### 2. Order processing



\- Accepts order events through a REST endpoint.

\- Validates order references, SKUs and requested quantities.

\- Deducts stock using a conditional atomic SQL update.

\- Prevents stock from becoming negative through concurrent requests.

\- Returns HTTP 409 when sufficient stock is unavailable.



\### 3. Warehouse exception handling



The warehouse guide is available at `docs/warehouse-guide.md`.



It explains how frontline staff should investigate missing SKUs, invalid quantities, duplicate conflicts and insufficient-stock alerts.



\## Reconciliation results



The generated test file contained 500 rows.



| Final outcome | Rows |

|---|---:|

| Imported unchanged | 9 |

| Corrected and imported | 1 |

| Merged | 330 |

| Rejected | 160 |

| \*\*Total\*\* | \*\*500\*\* |



These are results from the synthetic test dataset, not live supplier data.



\## Project structure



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

│   └── generate\_inventory.py

├── sql/

│   └── verification.sql

├── docs/

│   └── warehouse-guide.md

├── inventory\_messy.csv

├── StockSync\_Pilot\_Pack.pdf

├── test-concurrency.ps1

├── .gitignore

├── README.md

├── mvnw

├── mvnw.cmd

└── pom.xml```



\## Setup and execution



\### Prerequisites



\- Java 21

\- PostgreSQL

\- Windows PowerShell or a compatible terminal



Create a PostgreSQL database:



```sql

CREATE DATABASE stocksync\_db;

```



Configure `src/main/resources/application.properties` with your local PostgreSQL credentials.



Do not commit database passwords or other secrets.



\### Run the application



From the project root:



```powershell

.\\mvnw.cmd clean compile

.\\mvnw.cmd spring-boot:run

```



The application runs at:



`http://localhost:8080`



\### Generate the sample inventory



```powershell

python scripts/generate\_inventory.py

```



\### Import the CSV



Send a POST request to `/api/import` with the local CSV path:



```json

{

&#x20; "filePath": "C:\\\\path\\\\to\\\\StockSync\\\\inventory\_messy.csv"

}

```



\### API endpoints



| Method | Endpoint | Purpose |

|---|---|---|

| POST | `/api/import` | Import and reconcile a CSV file |

| GET | `/api/products` | List products |

| GET | `/api/products/{sku}` | Retrieve a product by SKU |

| POST | `/api/orders` | Process an order |



Example order request:



```json

{

&#x20; "orderReference": "ORDER-1001",

&#x20; "sku": "SKU1001",

&#x20; "quantity": 1

}

```



A successful order is confirmed and deducts available stock. An order that cannot be fulfilled returns HTTP 409.



\## Concurrency protection



The stock deduction uses a conditional database update:



```sql

UPDATE products

SET quantity = quantity - :requested,

&#x20;   available\_quantity = available\_quantity - :requested

WHERE sku = :sku

&#x20; AND available\_quantity >= :requested;

```



The application checks the affected-row count. If no row is updated, the order is not confirmed.



The concurrency test creates a product with one available unit and submits two simultaneous order requests. It verifies that exactly one succeeds and the remaining stock is zero.



Run the test suite:



```powershell

.\\mvnw.cmd test

```



The PowerShell concurrency demonstration can also be run with:



```powershell

.\\test-concurrency.ps1

```



\## Engineering \& AI Log



\### Tools used



\- ChatGPT: design discussion, code scaffolding, debugging assistance, test planning and documentation drafting.

\- Java 21 and Spring Boot: backend implementation.

\- PostgreSQL: persistent inventory and order records.

\- Maven Wrapper and JUnit: build and automated testing.

\- Python: synthetic inventory dataset generation.

\- PowerShell: API requests and concurrency demonstration.



\### Actual AI assistance



AI assistance was used to help structure the entities, repositories, service layer, REST controllers, validation flow, SQL stock-deduction approach, test scenarios and documentation.



The implementation was run locally and checked through compilation, database queries, API requests and automated tests. Generated code was reviewed and adjusted during implementation.



\### Design decision and alternative considered



\*\*Chosen:\*\* Conditional atomic SQL stock deduction.



\*\*Alternative considered:\*\* Read the current quantity into application memory, check whether enough stock exists, and then update it.



The alternative can allow two simultaneous requests to read the same last unit before either update is committed. The conditional database update makes the stock check and deduction one database operation, so only one competing request can claim the final unit.



\### Rejected approach



A simple read-then-write stock update was not used because it does not safely protect the last unit under concurrent requests. The implementation instead uses a conditional update and checks the affected-row count.



\### Hardest case tested



Two simultaneous orders attempted to purchase the last available unit.



The expected safe result was one confirmed order, one rejected order and zero remaining stock. The PowerShell demonstration returned one success and one HTTP 409 response. The automated JUnit concurrency test also verifies this invariant against PostgreSQL.



\### Known limitations and next improvements



\- The current CSV reader is designed for the generated simple CSV sample; production use needs a robust CSV parser that handles quoted fields and embedded delimiters.

\- The import endpoint currently accepts a local file path; production use should use a controlled file-upload process with access restrictions.

\- Duplicate merging and master-data corrections should require configurable business approval.

\- The prototype does not yet connect to a real supplier ERP or legacy desktop application.

\- Production deployment would require authentication, authorization, audit controls, monitoring, backups and a rollback procedure.



\## Pilot proposal



The accompanying `StockSync\_Pilot\_Pack.pdf` describes the proposed workflow, reconciliation results, pilot metric and warehouse frontline guide.



The proposed metric is stock-out cancellations per 100 accepted orders. The example baseline is explicitly assumed and must be replaced with measured supplier data before the pilot.



\## Disclaimer



StockSync is a proof-of-concept built using synthetic inventory data for an engineering assignment. It is not a production-ready inventory platform.

