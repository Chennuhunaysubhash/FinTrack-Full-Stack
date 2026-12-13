package com.fintrack.transaction.dto;

import com.fintrack.common.enums.Currency;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.validation.annotation.ValidAmount;
import com.fintrack.validation.annotation.ValidCurrency;
import com.fintrack.validation.annotation.ValidTransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Transaction update request")
public record TransactionUpdateRequest(
        @Schema(description = "Transaction type (INCOME or EXPENSE)", example = "INCOME")
        TransactionType type,

        @Schema(description = "Transaction amount (must be > 0)", example = "2000.00")
        @ValidAmount BigDecimal amount,

        @Schema(description = "Currency code", example = "USD")
        @ValidCurrency String currency,

        @Schema(description = "Category ID", example = "507f1f77bcf86cd799439012")
        String categoryId,

        @Schema(description = "Transaction description", example = "Salary deposit")
        String description,

        @Schema(description = "Payment method", example = "Bank Transfer")
        String paymentMethod,

        @Schema(description = "Transaction date", example = "2026-12-10")
        LocalDate transactionDate
) {
}
