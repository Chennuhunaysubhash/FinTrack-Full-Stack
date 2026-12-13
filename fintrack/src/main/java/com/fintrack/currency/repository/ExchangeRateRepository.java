package com.fintrack.currency.repository;

import com.fintrack.currency.document.ExchangeRate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ExchangeRateRepository extends MongoRepository<ExchangeRate, String> {

    Optional<ExchangeRate> findTopByBaseCurrencyAndTargetCurrencyOrderByTimestampDesc(String baseCurrency, String targetCurrency);

    List<ExchangeRate> findByBaseCurrency(String baseCurrency);

    Page<ExchangeRate> findByBaseCurrency(String baseCurrency, Pageable pageable);

    List<ExchangeRate> findByBaseCurrencyAndTargetCurrency(String baseCurrency, String targetCurrency);

    boolean existsByBaseCurrencyAndTargetCurrencyAndTimestampAfter(String baseCurrency, String targetCurrency, Instant timestamp);

    void deleteByBaseCurrencyAndTargetCurrency(String baseCurrency, String targetCurrency);

    void deleteByBaseCurrency(String baseCurrency);
}
