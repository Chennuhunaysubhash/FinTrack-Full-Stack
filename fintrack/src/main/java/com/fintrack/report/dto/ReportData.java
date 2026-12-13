package com.fintrack.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Schema(description = "Report data with financial summary")
public record ReportData(
        @Schema(description = "User ID", example = "507f1f77bcf86cd799439011")
        String userId,

        @Schema(description = "Report start date", example = "2026-12-01")
        LocalDate startDate,

        @Schema(description = "Report end date", example = "2026-12-31")
        LocalDate endDate,

        @Schema(description = "Currency code", example = "INR")
        String currency,

        @Schema(description = "Report type", example = "Custom")
        String reportType,

        @Schema(description = "Report generation timestamp", example = "2026-12-10T10:00:00Z")
        Instant generatedAt,

        @Schema(description = "Total income", example = "75000.00")
        BigDecimal totalIncome,

        @Schema(description = "Total expenses", example = "32000.00")
        BigDecimal totalExpenses,

        @Schema(description = "Net cash flow", example = "43000.00")
        BigDecimal netCashFlow,

        @Schema(description = "Savings rate percentage", example = "57.33")
        BigDecimal savingsRate,

        @Schema(description = "Category-wise expense breakdown")
        Map<String, BigDecimal> categoryBreakdown,

        @Schema(description = "List of transactions")
        List<TransactionSummary> transactions
) {
}
