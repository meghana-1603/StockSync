
package com.stocksync.repository;

import com.stocksync.entity.ImportRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImportRecordRepository extends JpaRepository<ImportRecord, Long> {

    List<ImportRecord> findByOutcome(String outcome);

    long countByOutcome(String outcome);
}
