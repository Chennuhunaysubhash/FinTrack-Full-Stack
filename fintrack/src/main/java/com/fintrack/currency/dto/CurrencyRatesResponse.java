package com.fintrack.currency.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Schema(description = "Currency exchange rates response")
public record CurrencyRatesResponse(
        @Schema(description = "Base currency code", example = "USD")
        String baseCurrency,

        @Schema(description = "Rates timestamp", example = "2026-12-10T10:00:00Z")
        Instant timestamp,

        @Schema(description = "List of exchange rates")
        List<CurrencyRateResponse> rates
) {
}
