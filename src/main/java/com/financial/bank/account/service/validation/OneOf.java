package com.financial.bank.account.service.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Constraint enforcing that one and only one of the groups is valid.
 */
@Constraint(validatedBy = OneOfValidator.class)
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface OneOf {

    /**
     * The default constraint validation error message.
     */
    String message() default "One and only one of the groups should match all the validation constraints";

    /**
     * One and only one of these validation groups must be valid for this constraint to be valid.
     */
    Class<?>[] fieldGroups() default {};

    /**
     * The validation groups this constraint belong to.
     */
    Class<?>[] groups() default {};

    /**
     * The constraint metadata.
     */
    Class<? extends Payload>[] payload() default {};

}
