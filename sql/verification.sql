-- 1. Verify all 500 import records have an outcome
SELECT outcome, COUNT(*) AS row_count
FROM import_records
GROUP BY outcome
ORDER BY outcome;

-- 2. Verify total imported source rows
SELECT COUNT(*) AS total_source_rows
FROM import_records;

-- 3. Verify reconciliation batch summary
SELECT
    file_name,
    total_rows,
    imported_unchanged,
    corrected_and_imported,
    merged,
    rejected
FROM import_batches
ORDER BY id DESC;

-- 4. Verify current inventory
SELECT
    sku,
    product_name,
    quantity,
    available_quantity
FROM products
ORDER BY sku;

-- 5. Verify processed customer orders
SELECT
    order_reference,
    sku,
    quantity,
    status
FROM customer_orders
ORDER BY id;

-- 6. Verify unresolved inventory exceptions
SELECT *
FROM inventory_exceptions
WHERE status = 'OPEN'
ORDER BY id;