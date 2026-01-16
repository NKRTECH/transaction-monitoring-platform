package com.gtrs.transaction.validation;

import com.gtrs.transaction.dto.TransactionRequest;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class BusinessRuleValidator {

    private static final Set<String> SUPPORTED_CURRENCIES = Set.of(
        "USD", "EUR", "GBP", "JPY", "CHF", "CAD", "AUD", "NZD", "INR", "CNY"
    );

    private static final BigDecimal MAX_TRANSACTION_AMOUNT = new BigDecimal("10000000");
    private static final BigDecimal MIN_TRANSACTION_AMOUNT = new BigDecimal("0.01");

    public List<String> validate(TransactionRequest request) {
        List<String> violations = new ArrayList<>();

        validateAmount(request, violations);
        validateCurrency(request, violations);
        validateTimestamp(request, violations);
        validateCounterparty(request, violations);

        return violations;
    }

    private void validateAmount(TransactionRequest request, List<String> violations) {
        if (request.getAmount() == null) {
            violations.add("Amount is required");
            return;
        }

        if (request.getAmount().compareTo(MIN_TRANSACTION_AMOUNT) < 0) {
            violations.add("Amount must be at least " + MIN_TRANSACTION_AMOUNT);
        }

        if (request.getAmount().compareTo(MAX_TRANSACTION_AMOUNT) > 0) {
            violations.add("Amount exceeds maximum allowed: " + MAX_TRANSACTION_AMOUNT);
        }
    }

    private void validateCurrency(TransactionRequest request, List<String> violations) {
        if (request.getCurrency() == null || request.getCurrency().isBlank()) {
            violations.add("Currency is required");
            return;
        }

        String currency = request.getCurrency().toUpperCase();
        if (!SUPPORTED_CURRENCIES.contains(currency)) {
            violations.add("Unsupported currency: " + currency + ". Supported: " + SUPPORTED_CURRENCIES);
        }
    }

    private void validateTimestamp(TransactionRequest request, List<String> violations) {
        if (request.getTransactionTimestamp() == null) {
            violations.add("Transaction timestamp is required");
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime maxFutureDate = now.plusDays(1);
        LocalDateTime maxPastDate = now.minusYears(1);

        if (request.getTransactionTimestamp().isAfter(maxFutureDate)) {
            violations.add("Transaction timestamp cannot be more than 1 day in the future");
        }

        if (request.getTransactionTimestamp().isBefore(maxPastDate)) {
            violations.add("Transaction timestamp cannot be more than 1 year in the past");
        }
    }

    private void validateCounterparty(TransactionRequest request, List<String> violations) {
        if (request.getCounterpartyId() == null || request.getCounterpartyId().isBlank()) {
            violations.add("Counterparty ID is required");
        }

        if (request.getCounterpartyName() == null || request.getCounterpartyName().isBlank()) {
            violations.add("Counterparty name is required");
        }
    }
}
