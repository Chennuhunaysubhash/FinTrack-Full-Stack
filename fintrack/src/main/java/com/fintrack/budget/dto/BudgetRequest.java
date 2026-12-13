package com.fintrack.budget.dto;

import com.fintrack.validation.annotation.ValidAmount;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Budget create request")
public record BudgetRequest(
        @Schema(description = "Budget amount (must be > 0)", example = "5000.00")
        @NotNull(message = "Amount is required")
        @ValidAmount BigDecimal amount,

        @Schema(description = "Category ID (optional for overall budget)", example = "507f1f77bcf86cd799439012")
        String categoryId,

        @Schema(description = "Budget period (first day of month)", example = "2026-12-01")
        @NotNull(message = "Period is required")
        LocalDate period
) {
}
