package com.gtrs.transaction.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gtrs.transaction.dto.*;
import com.gtrs.transaction.entity.Transaction;
import com.gtrs.transaction.entity.TransactionStatus;
import com.gtrs.transaction.exception.DuplicateResourceException;
import com.gtrs.transaction.exception.ResourceNotFoundException;
import com.gtrs.transaction.repository.TransactionRepository;
import com.gtrs.transaction.service.TransactionService;
import com.gtrs.transaction.specification.TransactionSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final ObjectMapper objectMapper;

    @Override
    public TransactionResponse createTransaction(TransactionRequest request) {
        log.info("Creating transaction with externalId: {}", request.getExternalId());

        if (transactionRepository.existsByExternalId(request.getExternalId())) {
            throw new DuplicateResourceException("Transaction with externalId " + request.getExternalId() + " already exists");
        }

        Transaction transaction = Transaction.builder()
                .externalId(request.getExternalId())
                .type(request.getType())
                .amount(request.getAmount())
                .currency(request.getCurrency().toUpperCase())
                .counterpartyId(request.getCounterpartyId())
                .counterpartyName(request.getCounterpartyName())
                .transactionTimestamp(request.getTransactionTimestamp())
                .description(request.getDescription())
                .metadata(serializeMetadata(request.getMetadata()))
                .status(TransactionStatus.PENDING)
                .build();

        Transaction saved = transactionRepository.save(transaction);
        log.info("Transaction created with id: {}", saved.getId());

        return TransactionResponse.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponse getTransaction(UUID id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
        return TransactionResponse.fromEntity(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponse getTransactionByExternalId(String externalId) {
        Transaction transaction = transactionRepository.findByExternalId(externalId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with externalId: " + externalId));
        return TransactionResponse.fromEntity(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionResponse> searchTransactions(TransactionSearchRequest searchRequest, Pageable pageable) {
        Specification<Transaction> spec = TransactionSpecification.buildSpecification(searchRequest);
        return transactionRepository.findAll(spec, pageable).map(TransactionResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getAllTransactions(Pageable pageable) {
        return transactionRepository.findAll(pageable).map(TransactionResponse::fromEntity);
    }

    @Override
    public TransactionResponse updateTransactionStatus(UUID id, StatusUpdateRequest request) {
        log.info("Updating transaction {} status to {}", id, request.getStatus());

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));

        transaction.setStatus(request.getStatus());
        Transaction updated = transactionRepository.save(transaction);

        log.info("Transaction {} status updated to {}", id, request.getStatus());
        return TransactionResponse.fromEntity(updated);
    }

    @Override
    public void deleteTransaction(UUID id) {
        if (!transactionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Transaction not found with id: " + id);
        }
        transactionRepository.deleteById(id);
        log.info("Transaction {} deleted", id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(TransactionStatus status) {
        return transactionRepository.countByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionStatsResponse getTransactionStats() {
        Map<String, Long> statusCounts = new HashMap<>();
        transactionRepository.countByStatusGrouped().forEach(row -> 
            statusCounts.put(row[0].toString(), (Long) row[1])
        );

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();

        return TransactionStatsResponse.builder()
                .totalTransactions(transactionRepository.count())
                .pendingCount(statusCounts.getOrDefault("PENDING", 0L))
                .validatedCount(statusCounts.getOrDefault("VALIDATED", 0L))
                .failedCount(statusCounts.getOrDefault("FAILED", 0L))
                .completedCount(statusCounts.getOrDefault("COMPLETED", 0L))
                .statusCounts(statusCounts)
                .transactionsToday(transactionRepository.countTransactionsSince(startOfDay))
                .build();
    }

    private String serializeMetadata(Map<String, Object> metadata) {
        if (metadata == null || metadata.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize metadata", e);
            return null;
        }
    }
}
