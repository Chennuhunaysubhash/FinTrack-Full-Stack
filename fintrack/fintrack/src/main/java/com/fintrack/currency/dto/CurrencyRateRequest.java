package com.fintrack.currency.dto;

import java.math.BigDecimal;

public record CurrencyRateRequest(String targetCurrency, BigDecimal rate) {}
