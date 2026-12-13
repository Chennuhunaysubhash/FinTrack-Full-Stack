package com.fintrack.budget.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Budget alert")
public record BudgetAlert(
        @Schema(description = "Alert threshold percentage", example = "80.00")
        BigDecimal threshold,

        @Schema(description = "Alert type (INFORMATIONAL, WARNING, EXCEEDED)", example = "INFORMATIONAL")
        String type,

        @Schema(description = "Alert message", example = "Budget alert for period 2026-12-01. Utilization: 80%")
        String message
) {
}
