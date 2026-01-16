package com.gtrs.transaction.repository;

import com.gtrs.transaction.entity.ValidationResult;
import com.gtrs.transaction.entity.ValidationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ValidationResultRepository extends JpaRepository<ValidationResult, UUID> {

    List<ValidationResult> findByTransactionId(UUID transactionId);

    List<ValidationResult> findByTransactionIdAndStatus(UUID transactionId, ValidationStatus status);

    @Query("SELECT vr FROM ValidationResult vr WHERE vr.transaction.id = :transactionId ORDER BY vr.processedAt DESC")
    List<ValidationResult> findByTransactionIdOrderByProcessedAtDesc(@Param("transactionId") UUID transactionId);

    @Query("SELECT COUNT(vr) FROM ValidationResult vr WHERE vr.status = :status")
    long countByStatus(@Param("status") ValidationStatus status);

    @Query("SELECT vr.ruleId, COUNT(vr) FROM ValidationResult vr WHERE vr.status = 'FAILED' GROUP BY vr.ruleId ORDER BY COUNT(vr) DESC")
    List<Object[]> findTopFailingRules();

    @Query("SELECT COUNT(vr) FROM ValidationResult vr WHERE vr.processedAt >= :since AND vr.status = :status")
    long countByStatusSince(@Param("status") ValidationStatus status, @Param("since") LocalDateTime since);
}
