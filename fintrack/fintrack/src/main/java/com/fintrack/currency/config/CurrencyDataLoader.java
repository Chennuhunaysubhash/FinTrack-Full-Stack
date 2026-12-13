package com.fintrack.currency.config;

import com.fintrack.currency.document.ExchangeRate;
import com.fintrack.currency.repository.ExchangeRateRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.Instant;

@Configuration
public class CurrencyDataLoader {

    @Bean
    CommandLineRunner seedExchangeRates(ExchangeRateRepository exchangeRateRepository) {
        return args -> {
            if (exchangeRateRepository.count() > 0) {
                return;
            }
            loadRatesFromFile(exchangeRateRepository, "INR");
        };
    }

    /**
     * Reads exchange rates from src/main/resources/rates.txt
     * Format per line: targetCurrency,rate
     * Deletes all existing rates for the base currency first, then inserts new ones.
     */
    public void loadRatesFromFile(ExchangeRateRepository exchangeRateRepository, String baseCurrency) {
        exchangeRateRepository.deleteByBaseCurrency(baseCurrency);
        Instant now = Instant.now();
        int count = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new ClassPathResource("rates.txt").getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(",", 2);
                if (parts.length != 2) {
                    continue;
                }
                String targetCurrency = parts[0].trim();
                BigDecimal rate = new BigDecimal(parts[1].trim());
                exchangeRateRepository.save(new ExchangeRate(
                        baseCurrency,
                        targetCurrency,
                        rate,
                        now,
                        "resource-file"
                ));
                count++;
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load exchange rates from rates.txt", e);
        }
        System.out.println("Seeded " + count + " exchange rates for " + baseCurrency + " from rates.txt");
    }
}
