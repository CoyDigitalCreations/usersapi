package com.santos.usersapi.validation;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PhoneValidatorTest {

    private PhoneValidator validator;
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        validator = new PhoneValidator();
        context = mock(ConstraintValidatorContext.class);
    }

    @Test
    void testTelefonosValidos() {
        // 10 dígitos sin código
        assertTrue(validator.isValid("5551234567", context));

        // Con código de país
        assertTrue(validator.isValid("+525551234567", context));
        assertTrue(validator.isValid("+15551234567", context));

        // Con espacios
        assertTrue(validator.isValid("+52 555 123 4567", context));
        assertTrue(validator.isValid("555 123 4567", context));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "", // Vacío
            "12345", // Muy corto
            "555123456789", // Muy largo
            "abcd123456", // Con letras
            "+52-555-123-4567", // Con guiones (no permitidos)
            "++525551234567", // Doble +
            "52 5551234567", // Código sin +
            "+52 555 12", // Incompleto
            "555-123-4567" // Con guiones
    })
    void testTelefonosInvalidos(String telefonoInvalido) {
        assertFalse(validator.isValid(telefonoInvalido, context));
    }

    @Test
    void testNullYBlank() {
        assertFalse(validator.isValid(null, context));
        assertFalse(validator.isValid("", context));
        assertFalse(validator.isValid("   ", context));
    }
}