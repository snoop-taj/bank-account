package com.financial.bank.account.service.validation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import javax.validation.Validator;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;

/**
 * Validator for @OneOf annotation, enforcing one and only one of the groups is valid.
 */
public class OneOfValidator implements ConstraintValidator<OneOf, Object> {

    private final Validator validator;

    private Class<?>[] fieldGroups;

    @Autowired
    public OneOfValidator(final Validator validator) {
        this.validator = validator;
    }

    @Override
    public void initialize(final OneOf constraintAnnotation) {
        fieldGroups = constraintAnnotation.fieldGroups();
    }

    @Override
    public boolean isValid(final Object value, final ConstraintValidatorContext context) {
        var violations = Arrays.stream(fieldGroups)
                .map(group -> validator.validate(value, group));

        var validFieldsCount = violations.filter(Set::isEmpty).count();

        context.disableDefaultConstraintViolation();

        if (validFieldsCount == 0) {
            context.buildConstraintViolationWithTemplate(String.format(
                    "One and only one of these groups should be valid: %s, found none",
                    Arrays.stream(fieldGroups).map(Class::getSimpleName).collect(Collectors.joining(", "))))
                    .addConstraintViolation();

            return false;
        }

        if (validFieldsCount > 1) {
            context.buildConstraintViolationWithTemplate(String.format(
                    "One and only one of these groups should be valid: %s, found %d",
                    Arrays.stream(fieldGroups).map(Class::getSimpleName).collect(Collectors.joining(", ")),
                    validFieldsCount))
                    .addConstraintViolation();

            return false;
        }

        return true;
    }

}
