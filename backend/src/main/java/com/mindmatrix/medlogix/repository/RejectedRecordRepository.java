package com.mindmatrix.medlogix.repository;

import com.mindmatrix.medlogix.model.RejectedRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RejectedRecordRepository extends JpaRepository<RejectedRecord, Long> {
    List<RejectedRecord> findTop200ByOrderByIdDesc();
}
