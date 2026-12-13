package com.fintrack.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Transaction summary for reports")
public record TransactionSummary(
        @Schema(description = "Transaction date", example = "2026-12-10")
        LocalDate transactionDate,

        @Schema(description = "Transaction type", example = "EXPENSE")
        String type,

        @Schema(description = "Category name", example = "Food")
        String category,

        @Schema(description = "Transaction amount", example = "1500.00")
        BigDecimal amount,

        @Schema(description = "Currency code", example = "INR")
        String currency,

        @Schema(description = "Transaction description", example = "Grocery shopping")
        String description
) {
}
