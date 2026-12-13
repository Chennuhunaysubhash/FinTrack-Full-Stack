package com.fintrack.validation.validator;

import com.fintrack.common.enums.Currency;
import com.fintrack.validation.annotation.ValidCurrency;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CurrencyValidator implements ConstraintValidator<ValidCurrency, String> {

    @Override
    public boolean isValid(String currency, ConstraintValidatorContext context) {
        if (currency == null) {
            return true;
        }
        try {
            Currency.valueOf(currency.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Unsupported currency: " + currency)
                    .addConstraintViolation();
            return false;
        }
    }
}
