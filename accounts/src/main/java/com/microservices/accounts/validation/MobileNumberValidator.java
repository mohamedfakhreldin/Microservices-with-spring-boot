package com.microservices.accounts.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class MobileNumberValidator implements ConstraintValidator<ValidMobile, String> {
    private static final String MOBILE_REGEX = "(^$|[0-9]{10})";

    @Override
    public void initialize(ValidMobile constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        return value.matches(MOBILE_REGEX);
    }
}
