package com.gtrs.transaction.dto;

import com.gtrs.transaction.entity.Transaction;
import com.gtrs.transaction.entity.TransactionStatus;
import com.gtrs.transaction.entity.TransactionType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionResponse {

    private UUID id;
    private String externalId;
    private TransactionType type;
    private BigDecimal amount;
    private String currency;
    private String counterpartyId;
    private String counterpartyName;
    private LocalDateTime transactionTimestamp;
    private TransactionStatus status;
    private String description;
    private Map<String, Object> metadata;
    private List<ValidationResultResponse> validationResults;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static TransactionResponse fromEntity(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .externalId(transaction.getExternalId())
                .type(transaction.getType())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .counterpartyId(transaction.getCounterpartyId())
                .counterpartyName(transaction.getCounterpartyName())
                .transactionTimestamp(transaction.getTransactionTimestamp())
                .status(transaction.getStatus())
                .description(transaction.getDescription())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .build();
    }
}
