package com.gtrs.transaction.entity;

public enum TransactionStatus {
    PENDING,
    VALIDATING,
    VALIDATED,
    FAILED,
    COMPLETED,
    CANCELLED,
    REJECTED
}
