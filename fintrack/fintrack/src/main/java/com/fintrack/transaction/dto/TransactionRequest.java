package com.fintrack.transaction.dto;

import com.fintrack.common.enums.Currency;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.validation.annotation.ValidAmount;
import com.fintrack.validation.annotation.ValidCurrency;
import com.fintrack.validation.annotation.ValidTransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Transaction create request")
public record TransactionRequest(
        @Schema(description = "Transaction type (INCOME or EXPENSE)", example = "EXPENSE")
        @NotNull(message = "Transaction type is required")
        @ValidTransactionType String type,

        @Schema(description = "Transaction amount (must be > 0)", example = "1500.00")
        @NotNull(message = "Amount is required")
        @ValidAmount BigDecimal amount,

        @Schema(description = "Currency code", example = "INR")
        @NotBlank(message = "Currency is required")
        @ValidCurrency String currency,

        @Schema(description = "Category ID", example = "507f1f77bcf86cd799439012")
        String categoryId,

        @Schema(description = "Transaction description", example = "Grocery shopping")
        String description,

        @Schema(description = "Payment method", example = "UPI")
        String paymentMethod,

        @Schema(description = "Transaction date", example = "2026-12-10")
        @NotNull(message = "Transaction date is required")
        LocalDate transactionDate
) {
}
