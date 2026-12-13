package com.fintrack.validation.validator;

import com.fintrack.common.enums.TransactionType;
import com.fintrack.validation.annotation.ValidTransactionType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TransactionTypeValidator implements ConstraintValidator<ValidTransactionType, String> {

    @Override
    public boolean isValid(String type, ConstraintValidatorContext context) {
        if (type == null) {
            return true;
        }
        try {
            TransactionType.valueOf(type.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Unsupported transaction type: " + type)
                    .addConstraintViolation();
            return false;
        }
    }
}
