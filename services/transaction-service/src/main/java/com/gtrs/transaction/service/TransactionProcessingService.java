package com.gtrs.transaction.service;

import com.gtrs.transaction.dto.TransactionRequest;
import com.gtrs.transaction.dto.TransactionResponse;

import java.util.UUID;

public interface TransactionProcessingService {

    TransactionResponse ingestTransaction(TransactionRequest request);

    TransactionResponse processTransaction(UUID transactionId);

    TransactionResponse markAsValidating(UUID transactionId);

    TransactionResponse markAsValidated(UUID transactionId);

    TransactionResponse markAsFailed(UUID transactionId, String reason);

    TransactionResponse markAsCompleted(UUID transactionId);

    TransactionResponse cancelTransaction(UUID transactionId, String reason);
}
