package com.fintrack.validation.validator;

import com.fintrack.validation.annotation.ValidTransactionType;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTypeValidatorTest {

    private TransactionTypeValidator validator;
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        validator = new TransactionTypeValidator();
        context = Mockito.mock(ConstraintValidatorContext.class, Mockito.RETURNS_DEEP_STUBS);
    }

    @Test
    void isValid_shouldReturnTrueForINCOME() {
        assertTrue(validator.isValid("INCOME", context));
    }

    @Test
    void isValid_shouldReturnTrueForEXPENSE() {
        assertTrue(validator.isValid("EXPENSE", context));
    }

    @Test
    void isValid_shouldReturnTrueForLowercaseIncome() {
        assertTrue(validator.isValid("income", context));
    }

    @Test
    void isValid_shouldReturnTrueForLowercaseExpense() {
        assertTrue(validator.isValid("expense", context));
    }

    @Test
    void isValid_shouldReturnFalseForInvalidType() {
        assertFalse(validator.isValid("TRANSFER", context));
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
