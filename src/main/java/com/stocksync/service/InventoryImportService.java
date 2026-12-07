
package com.stocksync.service;

import com.stocksync.entity.*;
import com.stocksync.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class InventoryImportService {

    private final ProductRepository productRepository;
    private final ImportRecordRepository recordRepository;
    private final ImportBatchRepository batchRepository;
    private final InventoryExceptionRepository exceptionRepository;

    public InventoryImportService(
            ProductRepository productRepository,
            ImportRecordRepository recordRepository,
            ImportBatchRepository batchRepository,
            InventoryExceptionRepository exceptionRepository) {
        this.productRepository = productRepository;
        this.recordRepository = recordRepository;
        this.batchRepository = batchRepository;
        this.exceptionRepository = exceptionRepository;
    }

    @Transactional
    public ImportBatch importCsv(String filePath) throws IOException {

        int unchanged = 0;
        int corrected = 0;
        int merged = 0;
        int rejected = 0;
        int rowNumber = 1;

        Map<String, Product> processed = new HashMap<>();

        try (BufferedReader reader =
                     Files.newBufferedReader(Path.of(filePath))) {

            String line;
            reader.readLine(); // Skip CSV header

            while ((line = reader.readLine()) != null) {
                rowNumber++;

                String[] columns = line.split(",", -1);

                String sku = columns.length > 0 ? columns[0].trim() : "";
                String name = columns.length > 1 ? columns[1].trim() : "";
                String rawQuantity = columns.length > 2
                        ? columns[2].trim() : "";

                String outcome;
                String reason = null;
                String mergedToSku = null;

                if (sku.isBlank()) {
                    outcome = "REJECTED";
                    reason = "Missing SKU";
                    rejected++;

                } else if (name.isBlank()) {
                    outcome = "REJECTED";
                    reason = "Missing product name";
                    rejected++;

                } else {
                    Integer quantity = parseQuantity(rawQuantity);

                    if (quantity == null) {
                        outcome = "REJECTED";
                        reason = "Invalid or negative quantity: " + rawQuantity;
                        rejected++;

                    } else {
                        Product existing = processed.get(sku);

                        if (existing == null) {
                            existing = productRepository.findBySku(sku)
                                    .orElse(null);
                        }

                        if (existing != null) {
                            if (existing.getProductName()
                                    .equalsIgnoreCase(name)) {

                                int newQuantity =
                                        existing.getQuantity() + quantity;

                                existing.setQuantity(newQuantity);
                                existing.setAvailableQuantity(
                                        existing.getAvailableQuantity()
                                                + quantity
                                );

                                productRepository.save(existing);
                                processed.put(sku, existing);

                                outcome = "MERGED";
                                reason = "Duplicate SKU with matching product name";
                                mergedToSku = sku;
                                merged++;

                            } else {
                                outcome = "REJECTED";
                                reason = "SKU conflicts with an existing product name";
                                rejected++;
                            }

                        } else {
                            Product product =
                                    new Product(sku, name, quantity);

                            productRepository.save(product);
                            processed.put(sku, product);

                            if (rawQuantity.matches("(?i)^\\d+\\s*pcs$")) {
                                outcome = "CORRECTED";
                                reason = "Removed pcs unit from quantity";
                                corrected++;
                            } else {
                                outcome = "IMPORTED_UNCHANGED";
                                unchanged++;
                            }
                        }
                    }
                }

                recordRepository.save(new ImportRecord(
                        rowNumber,
                        sku,
                        name,
                        rawQuantity,
                        outcome,
                        reason,
                        mergedToSku
                ));

                if ("REJECTED".equals(outcome)) {
                    exceptionRepository.save(new InventoryException(
                            rowNumber,
                            "IMPORT_REJECTION",
                            reason,
                            sku.isBlank() ? null : sku
                    ));
                }
            }
        }

        ImportBatch batch = new ImportBatch("inventory_messy.csv");
        batch.setTotalRows(rowNumber - 1);
        batch.setImportedUnchanged(unchanged);
        batch.setCorrectedAndImported(corrected);
        batch.setMerged(merged);
        batch.setRejected(rejected);

        return batchRepository.save(batch);
    }

    private Integer parseQuantity(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }

        if (raw.matches("^\\d+$")) {
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                return null;
            }
        }

        Pattern pattern = Pattern.compile("(?i)^(\\d+)\\s*pcs$");
        Matcher matcher = pattern.matcher(raw);

        if (matcher.matches()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException ex) {
                return null;
            }
        }

        return null;
    }
}
