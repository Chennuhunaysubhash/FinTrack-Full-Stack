package com.fintrack.budget.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "Budget response with spending details")
public record BudgetResponse(
        @Schema(description = "Budget ID", example = "507f1f77bcf86cd799439014")
        String id,

        @Schema(description = "User ID", example = "507f1f77bcf86cd799439011")
        String userId,

        @Schema(description = "Category ID (null for overall budget)", example = "507f1f77bcf86cd799439012")
        String categoryId,

        @Schema(description = "Budget amount", example = "5000.00")
        BigDecimal amount,

        @Schema(description = "Budget period (first day of month)", example = "2026-12-01")
        LocalDate period,

        @Schema(description = "Amount spent in period", example = "3500.00")
        BigDecimal spentAmount,

        @Schema(description = "Remaining amount", example = "1500.00")
        BigDecimal remainingAmount,

        @Schema(description = "Utilization percentage", example = "70.00")
        BigDecimal utilizationPercentage,

        @Schema(description = "Budget status (WITHIN, APPROACHING, WARNING, EXCEEDED)", example = "WITHIN")
        String status,

        @Schema(description = "Budget alerts")
        List<BudgetAlert> alerts,

        @Schema(description = "Creation timestamp", example = "2026-12-10T10:00:00Z")
        Instant createdAt,

        @Schema(description = "Last update timestamp", example = "2026-12-10T10:00:00Z")
        Instant updatedAt
) {
}
