package com.santos.usersapi.annotation;

import com.santos.usersapi.validation.UniqueTaxIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = UniqueTaxIdValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface UniqueTaxId {
    String message() default "El tax_id ya existe en el sistema";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}