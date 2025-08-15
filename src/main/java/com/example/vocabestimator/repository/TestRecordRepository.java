// TestRecordRepository.java
package com.example.vocabestimator.repository;

import com.example.vocabestimator.model.TestRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TestRecordRepository extends JpaRepository<TestRecord, Long> {
    List<TestRecord> findByUserIdOrderByTimestampDesc(Long userId);
}
