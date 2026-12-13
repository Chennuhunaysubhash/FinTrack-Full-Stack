package com.fintrack.currency.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Currency conversion response")
public record CurrencyConvertResponse(
        @Schema(description = "Original amount", example = "100.00")
        BigDecimal originalAmount,

        @Schema(description = "Original currency code", example = "USD")
        String originalCurrency,

        @Schema(description = "Converted amount", example = "8350.00")
        BigDecimal convertedAmount,

        @Schema(description = "Target currency code", example = "INR")
        String targetCurrency,

        @Schema(description = "Exchange rate used", example = "83.50")
        BigDecimal exchangeRate,

        @Schema(description = "Rate timestamp", example = "2026-12-10T10:00:00Z")
        Instant rateTimestamp,

        @Schema(description = "Rate provider", example = "internal")
        String provider
) {
}
