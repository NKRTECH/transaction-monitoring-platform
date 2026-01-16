package com.gtrs.transaction.controller;

import com.gtrs.transaction.dto.*;
import com.gtrs.transaction.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Transaction management APIs")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    @Operation(summary = "Create a new transaction", description = "Creates a new transaction record")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Transaction created"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Duplicate transaction")
    })
    public ResponseEntity<ApiResponse<TransactionResponse>> createTransaction(
            @Valid @RequestBody TransactionRequest request) {
        TransactionResponse response = transactionService.createTransaction(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Transaction created successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by ID", description = "Retrieves a transaction by its UUID")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransaction(
            @Parameter(description = "Transaction UUID") @PathVariable UUID id) {
        TransactionResponse response = transactionService.getTransaction(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/external/{externalId}")
    @Operation(summary = "Get transaction by external ID", description = "Retrieves a transaction by its external ID")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransactionByExternalId(
            @Parameter(description = "External transaction ID") @PathVariable String externalId) {
        TransactionResponse response = transactionService.getTransactionByExternalId(externalId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "Get all transactions", description = "Retrieves all transactions with pagination")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getAllTransactions(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<TransactionResponse> response = transactionService.getAllTransactions(pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search transactions", description = "Search transactions with filters")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> searchTransactions(
            @ModelAttribute TransactionSearchRequest searchRequest,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<TransactionResponse> response = transactionService.searchTransactions(searchRequest, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update transaction status", description = "Updates the status of a transaction")
    public ResponseEntity<ApiResponse<TransactionResponse>> updateTransactionStatus(
            @Parameter(description = "Transaction UUID") @PathVariable UUID id,
            @Valid @RequestBody StatusUpdateRequest request) {
        TransactionResponse response = transactionService.updateTransactionStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Transaction status updated"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete transaction", description = "Deletes a transaction by ID")
    public ResponseEntity<ApiResponse<Void>> deleteTransaction(
            @Parameter(description = "Transaction UUID") @PathVariable UUID id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Transaction deleted successfully"));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get transaction statistics", description = "Retrieves transaction statistics and counts")
    public ResponseEntity<ApiResponse<TransactionStatsResponse>> getTransactionStats() {
        TransactionStatsResponse stats = transactionService.getTransactionStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
