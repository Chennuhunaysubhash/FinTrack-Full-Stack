package com.fintrack.validation.validator;

import com.fintrack.validation.annotation.ValidCurrency;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

class CurrencyValidatorTest {

    private CurrencyValidator validator;
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        validator = new CurrencyValidator();
        context = Mockito.mock(ConstraintValidatorContext.class, Mockito.RETURNS_DEEP_STUBS);
    }

    @Test
    void isValid_shouldReturnTrueForINR() {
        assertTrue(validator.isValid("INR", context));
    }

    @Test
    void isValid_shouldReturnTrueForUSD() {
        assertTrue(validator.isValid("USD", context));
    }

    @Test
    void isValid_shouldReturnTrueForEUR() {
        assertTrue(validator.isValid("EUR", context));
    }

    @Test
    void isValid_shouldReturnTrueForGBP() {
        assertTrue(validator.isValid("GBP", context));
    }

    @Test
    void isValid_shouldReturnTrueForAED() {
        assertTrue(validator.isValid("AED", context));
    }

    @Test
    void isValid_shouldReturnTrueForJPY() {
        assertTrue(validator.isValid("JPY", context));
    }

    @Test
    void isValid_shouldReturnTrueForLowercaseCurrency() {
        assertTrue(validator.isValid("inr", context));
    }

    @Test
    void isValid_shouldReturnFalseForUnsupportedCurrency() {
        assertFalse(validator.isValid("XYZ", context));
    }

    @Test
    void isValid_shouldReturnFalseForEmptyString() {
        assertFalse(validator.isValid("", context));
    }

    @Test
    void isValid_shouldReturnTrueForNull() {
        assertTrue(validator.isValid(null, context));
    }
}
