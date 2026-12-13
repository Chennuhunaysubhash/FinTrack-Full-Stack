package com.fintrack.transaction.dto;

import com.fintrack.common.enums.Currency;
import com.fintrack.common.enums.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "Transaction response")
public record TransactionResponse(
        @Schema(description = "Transaction ID", example = "507f1f77bcf86cd799439013")
        String id,

        @Schema(description = "User ID", example = "507f1f77bcf86cd799439011")
        String userId,

        @Schema(description = "Transaction type", example = "EXPENSE")
        TransactionType type,

        @Schema(description = "Transaction amount", example = "1500.00")
        BigDecimal amount,

        @Schema(description = "Currency code", example = "INR")
        Currency currency,

        @Schema(description = "Category ID", example = "507f1f77bcf86cd799439012")
        String categoryId,

        @Schema(description = "Transaction description", example = "Grocery shopping")
        String description,

        @Schema(description = "Payment method", example = "UPI")
        String paymentMethod,

        @Schema(description = "Transaction date", example = "2026-12-10")
        LocalDate transactionDate,

        @Schema(description = "Creation timestamp", example = "2026-12-10T10:00:00Z")
        Instant createdAt,

        @Schema(description = "Last update timestamp", example = "2026-12-10T10:00:00Z")
        Instant updatedAt
) {
}
