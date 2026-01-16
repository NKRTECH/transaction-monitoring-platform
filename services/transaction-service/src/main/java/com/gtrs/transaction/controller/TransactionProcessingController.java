package com.gtrs.transaction.controller;

import com.gtrs.transaction.dto.ApiResponse;
import com.gtrs.transaction.dto.TransactionRequest;
import com.gtrs.transaction.dto.TransactionResponse;
import com.gtrs.transaction.service.TransactionProcessingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/transactions/process")
@RequiredArgsConstructor
@Tag(name = "Transaction Processing", description = "Transaction workflow and processing APIs")
public class TransactionProcessingController {

    private final TransactionProcessingService processingService;

    @PostMapping("/ingest")
    @Operation(summary = "Ingest a new transaction", description = "Validates and ingests a new transaction into the system")
    public ResponseEntity<ApiResponse<TransactionResponse>> ingestTransaction(
            @Valid @RequestBody TransactionRequest request) {
        TransactionResponse response = processingService.ingestTransaction(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Transaction ingested successfully"));
    }

    @PostMapping("/{id}/start")
    @Operation(summary = "Start processing", description = "Moves transaction to VALIDATING state")
    public ResponseEntity<ApiResponse<TransactionResponse>> startProcessing(@PathVariable UUID id) {
        TransactionResponse response = processingService.processTransaction(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Processing started"));
    }

    @PostMapping("/{id}/validate")
    @Operation(summary = "Mark as validated", description = "Marks transaction as successfully validated")
    public ResponseEntity<ApiResponse<TransactionResponse>> markValidated(@PathVariable UUID id) {
        TransactionResponse response = processingService.markAsValidated(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Transaction validated"));
    }

    @PostMapping("/{id}/fail")
    @Operation(summary = "Mark as failed", description = "Marks transaction as failed with reason")
    public ResponseEntity<ApiResponse<TransactionResponse>> markFailed(
            @PathVariable UUID id,
            @RequestParam(required = false, defaultValue = "Validation failed") String reason) {
        TransactionResponse response = processingService.markAsFailed(id, reason);
        return ResponseEntity.ok(ApiResponse.success(response, "Transaction marked as failed"));
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "Mark as completed", description = "Marks transaction as completed")
    public ResponseEntity<ApiResponse<TransactionResponse>> markCompleted(@PathVariable UUID id) {
        TransactionResponse response = processingService.markAsCompleted(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Transaction completed"));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel transaction", description = "Cancels a pending transaction")
    public ResponseEntity<ApiResponse<TransactionResponse>> cancelTransaction(
            @PathVariable UUID id,
            @RequestParam(required = false, defaultValue = "Cancelled by user") String reason) {
        TransactionResponse response = processingService.cancelTransaction(id, reason);
        return ResponseEntity.ok(ApiResponse.success(response, "Transaction cancelled"));
    }
}
