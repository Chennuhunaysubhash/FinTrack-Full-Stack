package com.fintrack.dashboard.dto;

import com.fintrack.common.enums.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Category-wise expense breakdown")
public record CategoryWiseResponse(
        @Schema(description = "Category ID", example = "507f1f77bcf86cd799439012")
        String categoryId,

        @Schema(description = "Category name", example = "Food")
        String categoryName,

        @Schema(description = "Transaction type", example = "EXPENSE")
        TransactionType type,

        @Schema(description = "Total amount for category", example = "5000.00")
        BigDecimal totalAmount,

        @Schema(description = "Number of transactions", example = "12")
        int transactionCount
) {
}
