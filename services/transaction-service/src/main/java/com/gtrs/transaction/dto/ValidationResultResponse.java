package com.gtrs.transaction.dto;

import com.gtrs.transaction.entity.ValidationResult;
import com.gtrs.transaction.entity.ValidationStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValidationResultResponse {

    private UUID id;
    private String ruleId;
    private String ruleName;
    private ValidationStatus status;
    private String errorCode;
    private String errorMessage;
    private String details;
    private LocalDateTime processedAt;

    public static ValidationResultResponse fromEntity(ValidationResult result) {
        return ValidationResultResponse.builder()
                .id(result.getId())
                .ruleId(result.getRuleId())
                .ruleName(result.getRuleName())
                .status(result.getStatus())
                .errorCode(result.getErrorCode())
                .errorMessage(result.getErrorMessage())
                .details(result.getDetails())
                .processedAt(result.getProcessedAt())
                .build();
    }
}
