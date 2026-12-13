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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CurrencyServiceTest {

    private ExchangeRateRepository exchangeRateRepository;
    private UserRepository userRepository;
    private CurrencyService currencyService;

    @BeforeEach
    void setUp() {
        exchangeRateRepository = mock(ExchangeRateRepository.class);
        userRepository = mock(UserRepository.class);
        currencyService = new CurrencyService(exchangeRateRepository, userRepository);
    }

    @Test
    void getSupportedCurrencies_shouldReturnRates() {
        CurrencyRatesResponse response = currencyService.getSupportedCurrencies();

        assertNotNull(response);
        assertNotNull(response.rates());
        assertFalse(response.rates().isEmpty());
        assertTrue(response.rates().stream().anyMatch(r -> "USD".equals(r.targetCurrency())));
        assertTrue(response.rates().stream().anyMatch(r -> "EUR".equals(r.targetCurrency())));
    }

    @Test
    void getExchangeRates_shouldReturnStoredRates() {
        String baseCurrency = "USD";
        ExchangeRate rate = new ExchangeRate(baseCurrency, "INR", new BigDecimal("83.50"), Instant.now(), "internal");
        when(exchangeRateRepository.findTopByBaseCurrencyAndTargetCurrencyOrderByTimestampDesc(baseCurrency, baseCurrency))
                .thenReturn(Optional.empty());
        when(exchangeRateRepository.findByBaseCurrency(baseCurrency))
                .thenReturn(List.of(rate));

        CurrencyRatesResponse response = currencyService.getExchangeRates(baseCurrency);

        assertNotNull(response);
        assertEquals(baseCurrency, response.baseCurrency());
        assertFalse(response.rates().isEmpty());
    }

    @Test
    void convertCurrency_sameCurrency_shouldReturnSameAmount() {
        CurrencyConvertRequest request = new CurrencyConvertRequest(
                new BigDecimal("100.00"),
                "USD",
                "USD"
        );

        CurrencyConvertResponse response = currencyService.convertCurrency(request);

        assertNotNull(response);
        assertEquals(new BigDecimal("100.00"), response.originalAmount());
        assertEquals(new BigDecimal("100.00"), response.convertedAmount());
        assertEquals(BigDecimal.ONE, response.exchangeRate());
    }

    @Test
    void convertCurrency_differentCurrency_shouldConvert() {
        CurrencyConvertRequest request = new CurrencyConvertRequest(
                new BigDecimal("100.00"),
                "USD",
                "INR"
        );
        when(exchangeRateRepository.findTopByBaseCurrencyAndTargetCurrencyOrderByTimestampDesc("USD", "INR"))
                .thenReturn(Optional.of(new ExchangeRate("USD", "INR", new BigDecimal("83.50"), Instant.now(), "internal")));

        CurrencyConvertResponse response = currencyService.convertCurrency(request);

        assertNotNull(response);
        assertEquals(new BigDecimal("100.00"), response.originalAmount());
        assertEquals(new BigDecimal("8350.00"), response.convertedAmount());
        assertEquals(new BigDecimal("83.50"), response.exchangeRate());
    }

    @Test
    void setPreferredCurrency_shouldUpdateAndReturn() {
        String userId = "user1";
        User user = new User("John", "john@example.com", "hash", List.of("USER"), "ACTIVE");
        user.setId(userId);
        UserPreferredCurrencyRequest request = new UserPreferredCurrencyRequest(Currency.USD);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserPreferredCurrencyResponse response = currencyService.setPreferredCurrency(userId, request);

        assertNotNull(response);
        assertEquals(userId, response.userId());
        assertEquals(Currency.USD, response.preferredCurrency());
        verify(userRepository).save(user);
    }

    @Test
    void setPreferredCurrency_userNotFound_shouldThrow() {
        String userId = "user1";
        UserPreferredCurrencyRequest request = new UserPreferredCurrencyRequest(Currency.USD);

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> currencyService.setPreferredCurrency(userId, request));
    }

    @Test
    void getPreferredCurrency_shouldReturnUserPreference() {
        String userId = "user1";
        User user = new User("John", "john@example.com", "hash", List.of("USER"), "ACTIVE");
        user.setId(userId);
        user.setPreferredCurrency(Currency.EUR);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        UserPreferredCurrencyResponse response = currencyService.getPreferredCurrency(userId);

        assertNotNull(response);
        assertEquals(userId, response.userId());
        assertEquals(Currency.EUR, response.preferredCurrency());
    }

    @Test
    void getPreferredCurrency_userNotFound_shouldThrow() {
        String userId = "user1";

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> currencyService.getPreferredCurrency(userId));
    }
}
