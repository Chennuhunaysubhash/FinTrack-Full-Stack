package com.fintrack.currency.controller;

import com.fintrack.currency.config.CurrencyDataLoader;
import com.fintrack.currency.dto.CurrencyConvertRequest;
import com.fintrack.currency.dto.CurrencyConvertResponse;
import com.fintrack.currency.dto.CurrencyRateRequest;
import com.fintrack.currency.dto.CurrencyRateResponse;
import com.fintrack.currency.dto.CurrencyRatesResponse;
import com.fintrack.currency.dto.UserPreferredCurrencyRequest;
import com.fintrack.currency.dto.UserPreferredCurrencyResponse;
import com.fintrack.currency.document.ExchangeRate;
import com.fintrack.currency.repository.ExchangeRateRepository;
import com.fintrack.currency.service.CurrencyService;
import com.fintrack.common.dto.ApiResponse;
import com.fintrack.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

@Tag(name = "Currency", description = "Multi-currency exchange rates and conversion")
@RestController
@RequestMapping("/api/currency")
public class CurrencyController {

    private final CurrencyService currencyService;
    private final ExchangeRateRepository exchangeRateRepository;
    private final CurrencyDataLoader currencyDataLoader;

    public CurrencyController(CurrencyService currencyService,
                              ExchangeRateRepository exchangeRateRepository,
                              CurrencyDataLoader currencyDataLoader) {
        this.currencyService = currencyService;
        this.exchangeRateRepository = exchangeRateRepository;
        this.currencyDataLoader = currencyDataLoader;
    }

    @Operation(
            summary = "Get supported currencies",
            description = "Retrieves a list of all supported currencies with their exchange rates",
            tags = {"Currency"}
    )
    @GetMapping("/currencies")
    public ResponseEntity<ApiResponse> getSupportedCurrencies() {
        CurrencyRatesResponse response = currencyService.getSupportedCurrencies();
        return ResponseEntity.ok(ApiResponse.success("Supported currencies retrieved", response));
    }

    @Operation(
            summary = "Get exchange rates",
            description = "Retrieves exchange rates for a base currency (defaults to INR)",
            tags = {"Currency"}
    )
    @GetMapping("/rates")
    public ResponseEntity<ApiResponse> getExchangeRates(
            @Parameter(description = "Base currency code (default: INR)", example = "USD")
            @RequestParam(required = false) String base) {
        String baseCurrency = base != null ? base : "INR";
        CurrencyRatesResponse response = currencyService.getExchangeRates(baseCurrency);
        return ResponseEntity.ok(ApiResponse.success("Exchange rates retrieved", response));
    }

    @PostMapping("/rates")
    public ResponseEntity<ApiResponse> addExchangeRate(
            @RequestParam String baseCurrency,
            @RequestParam String targetCurrency,
            @RequestParam BigDecimal rate,
            @RequestParam(required = false) String provider) {
        currencyService.storeExchangeRate(baseCurrency, targetCurrency, rate, provider != null ? provider : "manual");
        return ResponseEntity.ok(ApiResponse.success("Exchange rate added", null));
    }

    @Operation(
            summary = "Replace all exchange rates for a base currency",
            description = "Deletes existing rates for the base currency and inserts new ones (daily update)",
            tags = {"Currency"}
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Rates replaced")
    })
    @PutMapping("/rates/{baseCurrency}")
    public ResponseEntity<ApiResponse> replaceRatesForBase(
            @PathVariable String baseCurrency,
            @RequestBody List<CurrencyRateRequest> rates) {
        exchangeRateRepository.deleteByBaseCurrency(baseCurrency);
        Instant now = Instant.now();
        for (CurrencyRateRequest r : rates) {
            exchangeRateRepository.save(new ExchangeRate(
                    baseCurrency,
                    r.targetCurrency(),
                    r.rate(),
                    now,
                    "daily-update"
            ));
        }
        return ResponseEntity.ok(ApiResponse.success("Exchange rates replaced for " + baseCurrency, null));
    }

    @Operation(
            summary = "Upload exchange rates from a text file",
            description = "Uploads a text file (targetCurrency,rate per line), deletes all old rates for the base, and inserts new ones",
            tags = {"Currency"}
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Rates uploaded from file"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid file format")
    })
    @PostMapping("/rates/upload")
    public ResponseEntity<ApiResponse> uploadRatesFromFile(
            @RequestParam String baseCurrency,
            @RequestParam MultipartFile file) throws IOException {
        exchangeRateRepository.deleteByBaseCurrency(baseCurrency);
        Instant now = Instant.now();
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(",", 2);
                if (parts.length != 2) {
                    throw new IllegalArgumentException("Invalid line format: " + line);
                }
                String targetCurrency = parts[0].trim();
                BigDecimal rate = new BigDecimal(parts[1].trim());
                exchangeRateRepository.save(new ExchangeRate(
                        baseCurrency,
                        targetCurrency,
                        rate,
                        now,
                        "file-upload"
                ));
                count++;
            }
        }
        return ResponseEntity.ok(ApiResponse.success("Uploaded " + count + " exchange rates for " + baseCurrency + " from file", null));
    }

    @Operation(
            summary = "Reload exchange rates from backend resource file (rates.txt)",
            description = "Deletes all old rates for the base currency and reloads them from src/main/resources/rates.txt",
            tags = {"Currency"}
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Rates reloaded from resource file")
    })
    @PostMapping("/rates/reload")
    public ResponseEntity<ApiResponse> reloadRatesFromResource(
            @RequestParam String baseCurrency) {
        currencyDataLoader.loadRatesFromFile(exchangeRateRepository, baseCurrency);
        return ResponseEntity.ok(ApiResponse.success("Rates reloaded from rates.txt for " + baseCurrency, null));
    }

    @Operation(
            summary = "Convert currency",
            description = "Converts an amount from one currency to another using stored exchange rates",
            tags = {"Currency"}
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Currency converted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid currency conversion request")
    })
    @PostMapping("/convert")
    public ResponseEntity<ApiResponse> convertCurrency(@Parameter(description = "Currency conversion request", required = true)
                                                          @Valid @RequestBody CurrencyConvertRequest request) {
        try {
            CurrencyConvertResponse response = currencyService.convertCurrency(request);
            return ResponseEntity.ok(ApiResponse.success("Currency converted", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @Operation(
            summary = "Get preferred currency",
            description = "Retrieves the authenticated user's preferred display currency",
            tags = {"Currency"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/preferred")
    public ResponseEntity<ApiResponse> getPreferredCurrency(@AuthenticationPrincipal SecurityUser securityUser) {
        UserPreferredCurrencyResponse response = currencyService.getPreferredCurrency(securityUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Preferred currency retrieved", response));
    }

    @Operation(
            summary = "Set preferred currency",
            description = "Sets the authenticated user's preferred display currency",
            tags = {"Currency"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Preferred currency updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/preferred")
    public ResponseEntity<ApiResponse> setPreferredCurrency(@AuthenticationPrincipal SecurityUser securityUser,
                                                             @Parameter(description = "Preferred currency request", required = true)
                                                              @Valid @RequestBody UserPreferredCurrencyRequest request) {
        try {
            UserPreferredCurrencyResponse response = currencyService.setPreferredCurrency(securityUser.getId(), request);
            return ResponseEntity.ok(ApiResponse.success("Preferred currency updated", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
