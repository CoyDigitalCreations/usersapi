package com.santos.usersapi.annotation;

import com.santos.usersapi.validation.TaxIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = TaxIdValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTaxId {
    String message() default "RFC inválido. Debe tener formato: AAAA000101XXX (4 letras, 6 números, 3 caracteres alfanuméricos)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}