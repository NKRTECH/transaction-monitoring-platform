package com.gtrs.transaction.dto;

import com.gtrs.transaction.entity.TransactionStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatusUpdateRequest {

    @NotNull(message = "Status is required")
    private TransactionStatus status;

    private String reason;
}
