package com.santos.usersapi.annotation;

import com.santos.usersapi.validation.PhoneValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = PhoneValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPhone {
    String message() default "Teléfono inválido. Debe tener 10 dígitos y puede incluir código de país (+52, +1, etc)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}