
package com.stocksync.repository;

import com.stocksync.entity.InventoryException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryExceptionRepository
        extends JpaRepository<InventoryException, Long> {

    List<InventoryException> findByStatus(String status);

    long countByStatus(String status);
}
