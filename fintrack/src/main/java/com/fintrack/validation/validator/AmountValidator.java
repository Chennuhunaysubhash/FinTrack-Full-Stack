package com.fintrack.validation.validator;

import com.fintrack.validation.annotation.ValidAmount;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.math.BigDecimal;

public class AmountValidator implements ConstraintValidator<ValidAmount, BigDecimal> {

    private static final BigDecimal MAX_AMOUNT = new BigDecimal("999999999.99");

    @Override
    public boolean isValid(BigDecimal amount, ConstraintValidatorContext context) {
        if (amount == null) {
            return true;
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Amount must be greater than zero")
                    .addConstraintViolation();
            return false;
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Amount exceeds maximum allowed value")
                    .addConstraintViolation();
            return false;
        }
        return true;
    }
}
