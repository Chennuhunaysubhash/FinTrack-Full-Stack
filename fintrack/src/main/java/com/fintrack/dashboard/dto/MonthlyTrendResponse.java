package com.fintrack.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Monthly trend data")
public record MonthlyTrendResponse(
        @Schema(description = "Month (first day)", example = "2026-12-01")
        LocalDate month,

        @Schema(description = "Total income for month", example = "75000.00")
        BigDecimal income,

        @Schema(description = "Total expenses for month", example = "32000.00")
        BigDecimal expenses,

        @Schema(description = "Net cash flow for month", example = "43000.00")
        BigDecimal netCashFlow
) {
}
