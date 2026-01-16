package com.gtrs.transaction.specification;

import com.gtrs.transaction.dto.TransactionSearchRequest;
import com.gtrs.transaction.entity.Transaction;
import org.springframework.data.jpa.domain.Specification;

public class TransactionSpecification {

    public static Specification<Transaction> buildSpecification(TransactionSearchRequest request) {
        Specification<Transaction> spec = Specification.where(null);

        if (request.getExternalId() != null && !request.getExternalId().isBlank()) {
            spec = spec.and(hasExternalId(request.getExternalId()));
        }
        if (request.getType() != null) {
            spec = spec.and(hasType(request.getType()));
        }
        if (request.getStatus() != null) {
            spec = spec.and(hasStatus(request.getStatus()));
        }
        if (request.getCounterpartyId() != null && !request.getCounterpartyId().isBlank()) {
            spec = spec.and(hasCounterpartyId(request.getCounterpartyId()));
        }
        if (request.getCurrency() != null && !request.getCurrency().isBlank()) {
            spec = spec.and(hasCurrency(request.getCurrency()));
        }
        if (request.getMinAmount() != null) {
            spec = spec.and(amountGreaterThanOrEqual(request.getMinAmount()));
        }
        if (request.getMaxAmount() != null) {
            spec = spec.and(amountLessThanOrEqual(request.getMaxAmount()));
        }
        if (request.getStartDate() != null) {
            spec = spec.and(timestampAfter(request.getStartDate()));
        }
        if (request.getEndDate() != null) {
            spec = spec.and(timestampBefore(request.getEndDate()));
        }

        return spec;
    }

    private static Specification<Transaction> hasExternalId(String externalId) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("externalId")), "%" + externalId.toLowerCase() + "%");
    }

    private static Specification<Transaction> hasType(com.gtrs.transaction.entity.TransactionType type) {
        return (root, query, cb) -> cb.equal(root.get("type"), type);
    }

    private static Specification<Transaction> hasStatus(com.gtrs.transaction.entity.TransactionStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    private static Specification<Transaction> hasCounterpartyId(String counterpartyId) {
        return (root, query, cb) -> cb.equal(root.get("counterpartyId"), counterpartyId);
    }

    private static Specification<Transaction> hasCurrency(String currency) {
        return (root, query, cb) -> cb.equal(cb.upper(root.get("currency")), currency.toUpperCase());
    }

    private static Specification<Transaction> amountGreaterThanOrEqual(java.math.BigDecimal amount) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("amount"), amount);
    }

    private static Specification<Transaction> amountLessThanOrEqual(java.math.BigDecimal amount) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("amount"), amount);
    }

    private static Specification<Transaction> timestampAfter(java.time.LocalDateTime timestamp) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("transactionTimestamp"), timestamp);
    }

    private static Specification<Transaction> timestampBefore(java.time.LocalDateTime timestamp) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("transactionTimestamp"), timestamp);
    }
}
