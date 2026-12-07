
package com.stocksync.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_exceptions")
public class InventoryException {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer sourceRowNumber;

    @Column(nullable = false)
    private String exceptionType;

    @Column(length = 1000)
    private String description;

    private String sku;

    @Column(nullable = false)
    private String status = "OPEN";

    private LocalDateTime createdAt;

    public InventoryException() {}

    public InventoryException(Integer sourceRowNumber, String exceptionType,
                              String description, String sku) {
        this.sourceRowNumber = sourceRowNumber;
        this.exceptionType = exceptionType;
        this.description = description;
        this.sku = sku;
        this.status = "OPEN";
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Integer getSourceRowNumber() { return sourceRowNumber; }
    public String getExceptionType() { return exceptionType; }
    public String getDescription() { return description; }
    public String getSku() { return sku; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setStatus(String status) { this.status = status; }
}
