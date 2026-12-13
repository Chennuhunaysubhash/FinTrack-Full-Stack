package com.fintrack.validation.validator;

import com.fintrack.validation.annotation.ValidAmount;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AmountValidatorTest {

    private AmountValidator validator;
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        validator = new AmountValidator();
        context = Mockito.mock(ConstraintValidatorContext.class, Mockito.RETURNS_DEEP_STUBS);
    }

    @Test
    void isValid_shouldReturnTrueForPositiveAmount() {
        assertTrue(validator.isValid(new BigDecimal("100.00"), context));
    }

    @Test
    void isValid_shouldReturnTrueForSmallPositiveAmount() {
        assertTrue(validator.isValid(new BigDecimal("0.01"), context));
    }

    @Test
    void isValid_shouldReturnFalseForZero() {
        assertFalse(validator.isValid(BigDecimal.ZERO, context));
    }

    @Test
    void isValid_shouldReturnFalseForNegativeAmount() {
        assertFalse(validator.isValid(new BigDecimal("-50.00"), context));
    }

    @Test
    void isValid_shouldReturnTrueForNull() {
        assertTrue(validator.isValid(null, context));
    }

    @Test
    void isValid_shouldReturnFalseForAmountExceedingMax() {
        BigDecimal maxExceeded = new BigDecimal("999999999.99").add(new BigDecimal("0.01"));
        assertFalse(validator.isValid(maxExceeded, context));
    }

    @Test
    void isValid_shouldReturnTrueForMaxAmount() {
        assertTrue(validator.isValid(new BigDecimal("999999999.99"), context));
    }
}
