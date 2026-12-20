package com.stocksync.controller;

import com.stocksync.entity.ImportBatch;
import com.stocksync.service.InventoryImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/import")
public class ImportController {

    private final InventoryImportService importService;

    public ImportController(InventoryImportService importService) {
        this.importService = importService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> importInventory(
            @RequestParam("file") MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Please select a CSV file");
        }

        String fileName = file.getOriginalFilename();

        if (fileName == null || !fileName.toLowerCase().endsWith(".csv")) {
            return ResponseEntity.badRequest()
                    .body("Only CSV files are allowed");
        }

        // Remove any directory information from the supplied filename.
        fileName = fileName.replace("\\", "/");
        fileName = fileName.substring(fileName.lastIndexOf('/') + 1);

        try {
            ImportBatch batch =
                    importService.importCsv(file.getInputStream(), fileName);

            return ResponseEntity.ok(batch);

        } catch (IOException ex) {
            return ResponseEntity.badRequest()
                    .body("Unable to read CSV: " + ex.getMessage());
        }
    }
}
