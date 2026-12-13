package com.fintrack.dashboard.dto;

import com.fintrack.common.enums.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Recent transaction summary")
public record RecentTransactionResponse(
        @Schema(description = "Transaction ID", example = "507f1f77bcf86cd799439013")
        String id,

        @Schema(description = "Transaction type", example = "EXPENSE")
        TransactionType type,

        @Schema(description = "Transaction amount", example = "1500.00")
        BigDecimal amount,

        @Schema(description = "Currency code", example = "INR")
        String currency,

        @Schema(description = "Category ID", example = "507f1f77bcf86cd799439012")
        String categoryId,

        @Schema(description = "Category name", example = "Food")
        String categoryName,

        @Schema(description = "Transaction description", example = "Grocery shopping")
        String description,

        @Schema(description = "Transaction date", example = "2026-12-10")
        LocalDate transactionDate
) {
}
