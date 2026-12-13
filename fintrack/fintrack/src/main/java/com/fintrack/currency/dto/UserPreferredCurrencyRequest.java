package com.fintrack.currency.dto;

import com.fintrack.common.enums.Currency;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User preferred currency request")
public record UserPreferredCurrencyRequest(
        @Schema(description = "Preferred currency code", example = "USD")
        Currency preferredCurrency
) {
}
