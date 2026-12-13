package com.fintrack.currency.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Currency exchange rate")
public record CurrencyRateResponse(
        @Schema(description = "Base currency code", example = "USD")
        String baseCurrency,

        @Schema(description = "Target currency code", example = "INR")
        String targetCurrency,

        @Schema(description = "Exchange rate", example = "83.50")
        BigDecimal rate,

        @Schema(description = "Rate timestamp", example = "2026-12-10T10:00:00Z")
        Instant timestamp,

        @Schema(description = "Rate provider", example = "internal")
        String provider
) {
}
