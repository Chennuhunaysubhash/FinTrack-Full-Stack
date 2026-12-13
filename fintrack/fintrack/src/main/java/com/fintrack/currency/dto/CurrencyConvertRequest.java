package com.fintrack.currency.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Currency conversion request")
public record CurrencyConvertRequest(
        @Schema(description = "Amount to convert", example = "100.00")
        BigDecimal amount,

        @Schema(description = "Source currency code", example = "USD")
        String fromCurrency,

        @Schema(description = "Target currency code", example = "INR")
        String toCurrency
) {
}
