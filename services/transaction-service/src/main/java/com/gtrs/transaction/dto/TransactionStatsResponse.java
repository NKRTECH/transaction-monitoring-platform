package com.gtrs.transaction.dto;

import lombok.*;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionStatsResponse {

    private long totalTransactions;
    private long pendingCount;
    private long validatedCount;
    private long failedCount;
    private long completedCount;
    private Map<String, Long> statusCounts;
    private long transactionsToday;
}
