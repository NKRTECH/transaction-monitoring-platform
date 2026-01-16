package com.gtrs.transaction.dto;

import com.gtrs.transaction.entity.TransactionStatus;
import com.gtrs.transaction.entity.TransactionType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionSearchRequest {

    private String externalId;
    private TransactionType type;
    private TransactionStatus status;
    private String counterpartyId;
    private String currency;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}
