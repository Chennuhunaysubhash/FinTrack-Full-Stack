package com.fintrack.budget.dto;

import com.fintrack.validation.annotation.ValidAmount;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Budget update request")
public record BudgetUpdateRequest(
        @Schema(description = "Budget amount (must be > 0)", example = "6000.00")
        @ValidAmount BigDecimal amount,

        @Schema(description = "Category ID", example = "507f1f77bcf86cd799439012")
        String categoryId,

        @Schema(description = "Budget period (first day of month)", example = "2027-01-01")
        LocalDate period
) {
}
