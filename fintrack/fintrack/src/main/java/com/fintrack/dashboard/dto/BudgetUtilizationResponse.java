package com.fintrack.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Budget utilization data")
public record BudgetUtilizationResponse(
        @Schema(description = "Budget ID", example = "507f1f77bcf86cd799439014")
        String budgetId,

        @Schema(description = "Category ID", example = "507f1f77bcf86cd799439012")
        String categoryId,

        @Schema(description = "Category name", example = "Food")
        String categoryName,

        @Schema(description = "Budget amount", example = "5000.00")
        BigDecimal budgetAmount,

        @Schema(description = "Amount spent", example = "3500.00")
        BigDecimal spentAmount,

        @Schema(description = "Remaining amount", example = "1500.00")
        BigDecimal remainingAmount,

        @Schema(description = "Utilization percentage", example = "70.00")
        BigDecimal utilizationPercentage,

        @Schema(description = "Budget status (WITHIN, APPROACHING, WARNING, EXCEEDED)", example = "WITHIN")
        String status
) {
}
