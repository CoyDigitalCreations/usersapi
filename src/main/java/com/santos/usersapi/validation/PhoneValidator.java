package com.santos.usersapi.validation;

import com.santos.usersapi.annotation.ValidPhone;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class PhoneValidator implements ConstraintValidator<ValidPhone, String> {

    // Patrón para teléfono con código de país opcional
    // Ejemplos válidos: +15555555555, 5555555555, +52 5555555555
    private static final String PHONE_PATTERN = "^(\\+\\d{1,3}\\s?)?\\d{10}$";
    private static final Pattern pattern = Pattern.compile(PHONE_PATTERN);

    @Override
    public boolean isValid(String phone, ConstraintValidatorContext context) {
        if (phone == null || phone.isBlank()) {
            return false;
        }

        // Remover espacios en blanco
        String cleanPhone = phone.replaceAll("\\s", "");

        return pattern.matcher(cleanPhone).matches();
    }
}