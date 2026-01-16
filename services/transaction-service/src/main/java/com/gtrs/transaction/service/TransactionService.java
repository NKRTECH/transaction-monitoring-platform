package com.gtrs.transaction.service;

import com.gtrs.transaction.dto.*;
import com.gtrs.transaction.entity.Transaction;
import com.gtrs.transaction.entity.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface TransactionService {

    TransactionResponse createTransaction(TransactionRequest request);

    TransactionResponse getTransaction(UUID id);

    TransactionResponse getTransactionByExternalId(String externalId);

    Page<TransactionResponse> searchTransactions(TransactionSearchRequest searchRequest, Pageable pageable);

    Page<TransactionResponse> getAllTransactions(Pageable pageable);

    TransactionResponse updateTransactionStatus(UUID id, StatusUpdateRequest request);

    void deleteTransaction(UUID id);

    long countByStatus(TransactionStatus status);

    TransactionStatsResponse getTransactionStats();
}
