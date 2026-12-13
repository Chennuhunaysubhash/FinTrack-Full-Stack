package com.fintrack.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Dashboard summary response")
public record DashboardSummaryResponse(
        @Schema(description = "Total income for period", example = "75000.00")
        BigDecimal totalIncome,

        @Schema(description = "Total expenses for period", example = "32000.00")
        BigDecimal totalExpenses,

        @Schema(description = "Net cash flow (income - expenses)", example = "43000.00")
        BigDecimal netCashFlow,

        @Schema(description = "Savings rate percentage", example = "57.33")
        BigDecimal savingsRate,

        @Schema(description = "Currency code", example = "INR")
        String currency,

        @Schema(description = "Period start date", example = "2026-12-01")
        LocalDate startDate,

        @Schema(description = "Period end date", example = "2026-12-31")
        LocalDate endDate
) {
}
