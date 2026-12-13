package com.fintrack.recurring.dto;

import com.fintrack.common.enums.Currency;
import com.fintrack.common.enums.Frequency;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "Recurring payment response")
public record RecurringPaymentResponse(
        @Schema(description = "Recurring payment ID", example = "507f1f77bcf86cd799439015")
        String id,

        @Schema(description = "User ID", example = "507f1f77bcf86cd799439011")
        String userId,

        @Schema(description = "Payment description", example = "House Rent")
        String description,

        @Schema(description = "Payment amount", example = "8500.00")
        BigDecimal amount,

        @Schema(description = "Currency code", example = "INR")
        Currency currency,

        @Schema(description = "Frequency", example = "MONTHLY")
        Frequency frequency,

        @Schema(description = "Next payment date", example = "2027-01-01")
        LocalDate nextPaymentDate,

        @Schema(description = "Status (ACTIVE or PAUSED)", example = "ACTIVE")
        String status,

        @Schema(description = "Creation timestamp", example = "2026-12-10T10:00:00Z")
        Instant createdAt,

        @Schema(description = "Last update timestamp", example = "2026-12-10T10:00:00Z")
        Instant updatedAt
) {
}
