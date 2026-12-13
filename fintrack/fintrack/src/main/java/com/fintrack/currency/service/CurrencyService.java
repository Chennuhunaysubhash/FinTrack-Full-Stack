package com.fintrack.currency.service;

import com.fintrack.common.enums.Currency;
import com.fintrack.currency.document.ExchangeRate;
import com.fintrack.currency.dto.CurrencyConvertRequest;
import com.fintrack.currency.dto.CurrencyConvertResponse;
import com.fintrack.currency.dto.CurrencyRateResponse;
import com.fintrack.currency.dto.CurrencyRatesResponse;
import com.fintrack.currency.dto.UserPreferredCurrencyRequest;
import com.fintrack.currency.dto.UserPreferredCurrencyResponse;
import com.fintrack.currency.repository.ExchangeRateRepository;
import com.fintrack.user.document.User;
import com.fintrack.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CurrencyService {

    private static final String DEFAULT_PROVIDER = "internal";
    private static final BigDecimal DEFAULT_RATE = BigDecimal.ONE;

    private final ExchangeRateRepository exchangeRateRepository;
    private final UserRepository userRepository;

    public CurrencyService(ExchangeRateRepository exchangeRateRepository,
                           UserRepository userRepository) {
        this.exchangeRateRepository = exchangeRateRepository;
        this.userRepository = userRepository;
    }

    public CurrencyRatesResponse getSupportedCurrencies() {
        List<CurrencyRateResponse> rates = List.of(
                new CurrencyRateResponse("INR", "USD", BigDecimal.valueOf(0.012), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("INR", "EUR", BigDecimal.valueOf(0.011), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("INR", "GBP", BigDecimal.valueOf(0.0095), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("INR", "AED", BigDecimal.valueOf(0.044), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("INR", "JPY", BigDecimal.valueOf(1.8), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("USD", "INR", BigDecimal.valueOf(83.50), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("USD", "EUR", BigDecimal.valueOf(0.92), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("USD", "GBP", BigDecimal.valueOf(0.79), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("USD", "AED", BigDecimal.valueOf(3.67), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("USD", "JPY", BigDecimal.valueOf(149.50), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("EUR", "INR", BigDecimal.valueOf(90.50), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("EUR", "USD", BigDecimal.valueOf(1.09), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("EUR", "GBP", BigDecimal.valueOf(0.86), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("EUR", "AED", BigDecimal.valueOf(3.98), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("EUR", "JPY", BigDecimal.valueOf(162.50), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("GBP", "INR", BigDecimal.valueOf(105.50), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("GBP", "USD", BigDecimal.valueOf(1.27), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("GBP", "EUR", BigDecimal.valueOf(1.16), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("GBP", "AED", BigDecimal.valueOf(4.63), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("GBP", "JPY", BigDecimal.valueOf(189.50), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("AED", "INR", BigDecimal.valueOf(22.75), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("AED", "USD", BigDecimal.valueOf(0.27), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("AED", "EUR", BigDecimal.valueOf(0.25), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("AED", "GBP", BigDecimal.valueOf(0.22), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("AED", "JPY", BigDecimal.valueOf(40.80), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("JPY", "INR", BigDecimal.valueOf(0.56), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("JPY", "USD", BigDecimal.valueOf(0.0067), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("JPY", "EUR", BigDecimal.valueOf(0.0062), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("JPY", "GBP", BigDecimal.valueOf(0.0053), Instant.now(), DEFAULT_PROVIDER),
                new CurrencyRateResponse("JPY", "AED", BigDecimal.valueOf(0.0245), Instant.now(), DEFAULT_PROVIDER)
        );

        return new CurrencyRatesResponse("INR", Instant.now(), rates);
    }

    public CurrencyRatesResponse getExchangeRates(String baseCurrency) {
        Optional<ExchangeRate> latest = exchangeRateRepository.findTopByBaseCurrencyAndTargetCurrencyOrderByTimestampDesc(
                baseCurrency, baseCurrency);

        Instant now = Instant.now();

        List<CurrencyRateResponse> rates = exchangeRateRepository.findByBaseCurrency(baseCurrency).stream()
                .map(rate -> new CurrencyRateResponse(
                        rate.getBaseCurrency(),
                        rate.getTargetCurrency(),
                        rate.getRate(),
                        rate.getTimestamp(),
                        rate.getProvider()
                ))
                .toList();

        if (rates.isEmpty()) {
            return getSupportedCurrencies();
        }

        return new CurrencyRatesResponse(baseCurrency, now, rates);
    }

    public CurrencyConvertResponse convertCurrency(CurrencyConvertRequest request) {
        BigDecimal amount = request.amount();
        String fromCurrency = request.fromCurrency();
        String toCurrency = request.toCurrency();

        if (fromCurrency.equalsIgnoreCase(toCurrency)) {
            return new CurrencyConvertResponse(
                    amount,
                    fromCurrency,
                    amount,
                    toCurrency,
                    BigDecimal.ONE,
                    Instant.now(),
                    DEFAULT_PROVIDER
            );
        }

        Optional<ExchangeRate> rateDoc = exchangeRateRepository.findTopByBaseCurrencyAndTargetCurrencyOrderByTimestampDesc(
                fromCurrency, toCurrency);

        BigDecimal rate;
        Instant rateTimestamp;
        String provider;

        if (rateDoc.isPresent()) {
            rate = rateDoc.get().getRate();
            rateTimestamp = rateDoc.get().getTimestamp();
            provider = rateDoc.get().getProvider();
        } else {
            throw new IllegalArgumentException(
                    "Exchange rate not found for " + fromCurrency + " to " + toCurrency
            );
        }

        BigDecimal convertedAmount = amount.multiply(rate)
                .setScale(2, RoundingMode.HALF_UP);

        return new CurrencyConvertResponse(
                amount,
                fromCurrency,
                convertedAmount,
                toCurrency,
                rate,
                rateTimestamp,
                provider
        );
    }

    public UserPreferredCurrencyResponse setPreferredCurrency(String userId, UserPreferredCurrencyRequest request) {
        Optional<User> existing = userRepository.findById(userId);
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }

        User user = existing.get();
        user.setPreferredCurrency(request.preferredCurrency());
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);

        return new UserPreferredCurrencyResponse(user.getId(), user.getPreferredCurrency());
    }

    public UserPreferredCurrencyResponse getPreferredCurrency(String userId) {
        Optional<User> existing = userRepository.findById(userId);
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }

        User user = existing.get();
        return new UserPreferredCurrencyResponse(user.getId(), user.getPreferredCurrency());
    }

    public void storeExchangeRate(String baseCurrency, String targetCurrency, BigDecimal rate, String provider) {
        exchangeRateRepository.deleteByBaseCurrencyAndTargetCurrency(baseCurrency, targetCurrency);
        ExchangeRate er = new ExchangeRate(
                baseCurrency,
                targetCurrency,
                rate,
                Instant.now(),
                provider
        );
        exchangeRateRepository.save(er);
    }
}
