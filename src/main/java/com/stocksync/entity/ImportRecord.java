
package com.stocksync.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "import_records")
public class ImportRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer sourceRowNumber;

    private String rawSku;
    private String rawProductName;
    private String rawQuantity;

    @Column(nullable = false)
    private String outcome;

    private String reason;
    private String mergedToSku;

    private LocalDateTime createdAt;

    public ImportRecord() {}

    public ImportRecord(Integer sourceRowNumber, String rawSku,
                        String rawProductName, String rawQuantity,
                        String outcome, String reason, String mergedToSku) {
        this.sourceRowNumber = sourceRowNumber;
        this.rawSku = rawSku;
        this.rawProductName = rawProductName;
        this.rawQuantity = rawQuantity;
        this.outcome = outcome;
        this.reason = reason;
        this.mergedToSku = mergedToSku;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Integer getSourceRowNumber() { return sourceRowNumber; }
    public String getRawSku() { return rawSku; }
    public String getRawProductName() { return rawProductName; }
    public String getRawQuantity() { return rawQuantity; }
    public String getOutcome() { return outcome; }
    public String getReason() { return reason; }
    public String getMergedToSku() { return mergedToSku; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
