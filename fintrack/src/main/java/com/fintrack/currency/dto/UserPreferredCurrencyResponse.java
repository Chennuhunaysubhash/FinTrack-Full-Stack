package com.fintrack.currency.dto;

import com.fintrack.common.enums.Currency;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User preferred currency response")
public record UserPreferredCurrencyResponse(
        @Schema(description = "User ID", example = "507f1f77bcf86cd799439011")
        String userId,

        @Schema(description = "Preferred currency code", example = "USD")
        Currency preferredCurrency
) {
}
