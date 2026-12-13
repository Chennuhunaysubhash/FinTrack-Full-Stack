package com.fintrack.recurring.dto;

import com.fintrack.common.enums.Currency;
import com.fintrack.common.enums.Frequency;
import com.fintrack.validation.annotation.ValidAmount;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Recurring payment create request")
public record RecurringPaymentRequest(
        @Schema(description = "Payment description", example = "House Rent")
        @NotBlank(message = "Description is required")
        String description,

        @Schema(description = "Payment amount (must be > 0)", example = "8500.00")
        @NotNull(message = "Amount is required")
        @ValidAmount BigDecimal amount,

        @Schema(description = "Currency code", example = "INR")
        @NotNull(message = "Currency is required")
        String currency,

        @Schema(description = "Frequency (DAILY, WEEKLY, MONTHLY, QUARTERLY, YEARLY)", example = "MONTHLY")
        @NotNull(message = "Frequency is required")
        String frequency,

        @Schema(description = "Next payment date", example = "2027-01-01")
        @NotNull(message = "Next payment date is required")
        LocalDate nextPaymentDate,

        @Schema(description = "Status (ACTIVE or PAUSED)", example = "ACTIVE")
        String status
) {
}
