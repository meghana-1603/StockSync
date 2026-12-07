
package com.stocksync.controller;

import com.stocksync.entity.ImportBatch;
import com.stocksync.service.InventoryImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/import")
public class ImportController {

    private final InventoryImportService importService;

    public ImportController(InventoryImportService importService) {
        this.importService = importService;
    }

    public record ImportRequest(String filePath) {}

    @PostMapping
    public ResponseEntity<?> importInventory(
            @RequestBody ImportRequest request) {

        if (request.filePath() == null || request.filePath().isBlank()) {
            return ResponseEntity.badRequest()
                    .body("File path is required");
        }

        try {
            ImportBatch batch =
                    importService.importCsv(request.filePath());

            return ResponseEntity.ok(batch);

        } catch (IOException ex) {
            return ResponseEntity.badRequest()
                    .body("Unable to read CSV: " + ex.getMessage());
        }
    }
}
