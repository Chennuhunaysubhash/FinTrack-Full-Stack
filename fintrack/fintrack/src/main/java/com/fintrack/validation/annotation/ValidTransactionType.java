package com.fintrack.validation.annotation;

import com.fintrack.validation.validator.TransactionTypeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = TransactionTypeValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTransactionType {
    String message() default "Unsupported transaction type";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
