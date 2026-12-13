package com.fintrack.recurring.dto;

import com.fintrack.validation.annotation.ValidAmount;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Recurring payment update request")
public record RecurringPaymentUpdateRequest(
        @Schema(description = "Payment description", example = "House Rent (Updated)")
        String description,

        @Schema(description = "Payment amount (must be > 0)", example = "9000.00")
        @ValidAmount BigDecimal amount,

        @Schema(description = "Currency code", example = "INR")
        String currency,

        @Schema(description = "Frequency (DAILY, WEEKLY, MONTHLY, QUARTERLY, YEARLY)", example = "MONTHLY")
        String frequency,

        @Schema(description = "Next payment date", example = "2027-02-01")
        LocalDate nextPaymentDate,

        @Schema(description = "Status (ACTIVE or PAUSED)", example = "ACTIVE")
        String status
) {
}
