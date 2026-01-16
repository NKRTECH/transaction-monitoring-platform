package com.gtrs.transaction.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gtrs.transaction.dto.TransactionRequest;
import com.gtrs.transaction.dto.TransactionResponse;
import com.gtrs.transaction.entity.AuditAction;
import com.gtrs.transaction.entity.Transaction;
import com.gtrs.transaction.entity.TransactionStatus;
import com.gtrs.transaction.exception.BusinessRuleException;
import com.gtrs.transaction.exception.InvalidStateTransitionException;
import com.gtrs.transaction.exception.ResourceNotFoundException;
import com.gtrs.transaction.repository.TransactionRepository;
import com.gtrs.transaction.service.AuditService;
import com.gtrs.transaction.service.TransactionProcessingService;
import com.gtrs.transaction.validation.BusinessRuleValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TransactionProcessingServiceImpl implements TransactionProcessingService {

    private final TransactionRepository transactionRepository;
    private final AuditService auditService;
    private final BusinessRuleValidator businessRuleValidator;
    private final ObjectMapper objectMapper;

    private static final Map<TransactionStatus, Set<TransactionStatus>> VALID_TRANSITIONS = Map.of(
        TransactionStatus.PENDING, Set.of(TransactionStatus.VALIDATING, TransactionStatus.CANCELLED),
        TransactionStatus.VALIDATING, Set.of(TransactionStatus.VALIDATED, TransactionStatus.FAILED),
        TransactionStatus.VALIDATED, Set.of(TransactionStatus.COMPLETED, TransactionStatus.FAILED),
        TransactionStatus.FAILED, Set.of(TransactionStatus.PENDING),
        TransactionStatus.COMPLETED, Set.of(),
        TransactionStatus.CANCELLED, Set.of(),
        TransactionStatus.REJECTED, Set.of()
    );

    @Override
    public TransactionResponse ingestTransaction(TransactionRequest request) {
        log.info("Ingesting transaction with externalId: {}", request.getExternalId());

        // Validate business rules before creating
        List<String> violations = businessRuleValidator.validate(request);
        if (!violations.isEmpty()) {
            throw new BusinessRuleException("Business rule validation failed", violations);
        }

        // Check for duplicate
        if (transactionRepository.existsByExternalId(request.getExternalId())) {
            throw new BusinessRuleException("Duplicate transaction", 
                List.of("Transaction with externalId " + request.getExternalId() + " already exists"));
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
        
        auditService.logAction(AuditAction.CREATE, "Transaction", saved.getId().toString(),
                "Transaction ingested with externalId: " + request.getExternalId());

        log.info("Transaction ingested successfully with id: {}", saved.getId());
        return TransactionResponse.fromEntity(saved);
    }

    @Override
    public TransactionResponse processTransaction(UUID transactionId) {
        log.info("Processing transaction: {}", transactionId);
        
        Transaction transaction = findTransaction(transactionId);
        
        // Move to validating state
        TransactionStatus oldStatus = transaction.getStatus();
        validateStateTransition(oldStatus, TransactionStatus.VALIDATING);
        
        transaction.setStatus(TransactionStatus.VALIDATING);
        Transaction updated = transactionRepository.save(transaction);
        
        auditService.logStatusChange("Transaction", transactionId.toString(),
                oldStatus.name(), TransactionStatus.VALIDATING.name(), "Processing started");

        log.info("Transaction {} moved to VALIDATING state", transactionId);
        return TransactionResponse.fromEntity(updated);
    }

    @Override
    public TransactionResponse markAsValidating(UUID transactionId) {
        return updateStatus(transactionId, TransactionStatus.VALIDATING, "Validation started");
    }

    @Override
    public TransactionResponse markAsValidated(UUID transactionId) {
        return updateStatus(transactionId, TransactionStatus.VALIDATED, "Validation completed successfully");
    }

    @Override
    public TransactionResponse markAsFailed(UUID transactionId, String reason) {
        return updateStatus(transactionId, TransactionStatus.FAILED, reason);
    }

    @Override
    public TransactionResponse markAsCompleted(UUID transactionId) {
        return updateStatus(transactionId, TransactionStatus.COMPLETED, "Transaction completed");
    }

    @Override
    public TransactionResponse cancelTransaction(UUID transactionId, String reason) {
        log.info("Cancelling transaction: {}", transactionId);
        
        Transaction transaction = findTransaction(transactionId);
        TransactionStatus oldStatus = transaction.getStatus();
        
        if (oldStatus != TransactionStatus.PENDING) {
            throw new InvalidStateTransitionException(
                "Can only cancel transactions in PENDING state. Current state: " + oldStatus);
        }
        
        transaction.setStatus(TransactionStatus.CANCELLED);
        Transaction updated = transactionRepository.save(transaction);
        
        auditService.logStatusChange("Transaction", transactionId.toString(),
                oldStatus.name(), TransactionStatus.CANCELLED.name(), reason);

        log.info("Transaction {} cancelled", transactionId);
        return TransactionResponse.fromEntity(updated);
    }

    private TransactionResponse updateStatus(UUID transactionId, TransactionStatus newStatus, String reason) {
        Transaction transaction = findTransaction(transactionId);
        TransactionStatus oldStatus = transaction.getStatus();
        
        validateStateTransition(oldStatus, newStatus);
        
        transaction.setStatus(newStatus);
        Transaction updated = transactionRepository.save(transaction);
        
        auditService.logStatusChange("Transaction", transactionId.toString(),
                oldStatus.name(), newStatus.name(), reason);

        log.info("Transaction {} status updated from {} to {}", transactionId, oldStatus, newStatus);
        return TransactionResponse.fromEntity(updated);
    }

    private Transaction findTransaction(UUID transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + transactionId));
    }

    private void validateStateTransition(TransactionStatus from, TransactionStatus to) {
        Set<TransactionStatus> validTargets = VALID_TRANSITIONS.getOrDefault(from, Set.of());
        if (!validTargets.contains(to)) {
            throw new InvalidStateTransitionException(
                String.format("Invalid state transition from %s to %s", from, to));
        }
    }

    private String serializeMetadata(Map<String, Object> metadata) {
        if (metadata == null || metadata.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize metadata", e);
            return null;
        }
    }
}
