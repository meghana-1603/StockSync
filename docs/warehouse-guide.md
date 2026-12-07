\# StockSync – Warehouse Frontline Guide



\## Handling a "Sync Failed" Alert



\### What does "Sync Failed" mean?



StockSync could not safely reconcile an inventory record or process an order. The system may have detected missing product information, invalid quantities, duplicate conflicts, or insufficient available stock.



\*\*Do not manually change stock quantities to bypass an alert.\*\*



\## 1. First checks



When a Sync Failed alert appears:



1\. Note the affected SKU and source row number.

2\. Check whether the SKU exists in the inventory system.

3\. Verify the product name against the approved product catalogue.

4\. Check the source quantity for missing, negative, or invalid values.

5\. Check whether another order has already reserved or sold the available stock.

6\. Record the alert and its reference before taking action.



\## 2. Common problems and resolutions



| Alert / problem | What to check | Recommended action |

|---|---|---|

| Missing SKU | Source spreadsheet or legacy system | Ask the inventory supervisor to confirm the correct SKU |

| Invalid quantity | Quantity field and source format | Correct the source record and re-import after approval |

| Negative stock | Source inventory history | Verify with the supervisor; never convert it automatically to zero |

| Duplicate SKU | Product name and existing SKU | Confirm whether it is a genuine duplicate before merging |

| Product-name conflict | Approved product catalogue | Escalate for master-data correction |

| Insufficient stock / HTTP 409 | Available quantity and recent orders | Inform the order team that the order was not confirmed |



\## 3. Resolving a Sync Failed alert



1\. Do not retry repeatedly without identifying the cause.

2\. Preserve the original source record.

3\. Contact the inventory supervisor for corrections requiring approval.

4\. Record the approved correction and reason.

5\. Reprocess the corrected record through StockSync.

6\. Verify the final inventory quantity and import outcome.



\## 4. When to escalate



Escalate immediately when:



\- Stock becomes negative or does not match physical inventory.

\- A product appears under conflicting SKUs or names.

\- A confirmed order does not match the inventory deduction.

\- Reconciliation totals do not match the source row count.

\- The same exception repeatedly returns after correction.

\- The system is unavailable or database errors occur.



\## 5. Escalation information



Provide the technical team with:



\- Import batch ID

\- Source row number

\- SKU and product name

\- Raw quantity from the source

\- Error message or HTTP status

\- Relevant order reference

\- Steps already attempted



\## Golden rule



\*\*Never guess stock quantities or bypass a failed sync. Preserve the source data, record the exception, and escalate uncertain inventory changes.\*\*

