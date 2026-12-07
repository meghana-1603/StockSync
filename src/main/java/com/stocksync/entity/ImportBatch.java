
package com.stocksync.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "import_batches")
public class ImportBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fileName;

    private Integer totalRows;
    private Integer importedUnchanged;
    private Integer correctedAndImported;
    private Integer merged;
    private Integer rejected;

    private LocalDateTime createdAt;

    public ImportBatch() {}

    public ImportBatch(String fileName) {
        this.fileName = fileName;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getFileName() { return fileName; }
    public Integer getTotalRows() { return totalRows; }
    public Integer getImportedUnchanged() { return importedUnchanged; }
    public Integer getCorrectedAndImported() { return correctedAndImported; }
    public Integer getMerged() { return merged; }
    public Integer getRejected() { return rejected; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setTotalRows(Integer value) { this.totalRows = value; }
    public void setImportedUnchanged(Integer value) { this.importedUnchanged = value; }
    public void setCorrectedAndImported(Integer value) { this.correctedAndImported = value; }
    public void setMerged(Integer value) { this.merged = value; }
    public void setRejected(Integer value) { this.rejected = value; }
}
