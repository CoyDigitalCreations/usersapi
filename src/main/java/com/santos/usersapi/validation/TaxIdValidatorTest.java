package com.santos.usersapi.validation;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaxIdValidatorTest {

    private TaxIdValidator validator;
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        validator = new TaxIdValidator();
        context = mock(ConstraintValidatorContext.class);
    }

    @Test
    void testTaxIdValido() {
        // RFC válido: 4 letras + 6 números + 3 alfanuméricos
        assertTrue(validator.isValid("AARR990101XXX", context));
        assertTrue(validator.isValid("XAXX010101000", context));
        assertTrue(validator.isValid("SAME800101HDF", context));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "", // Vacío
            "12345", // Muy corto
            "AARR990101", // Muy largo
            "AA RR990101XXX", // Con espacios
            "aarr990101xxx", // Minúsculas
            "AARR990101X", // Incompleto
            "AARR991301XXX", // Mes inválido (13)
            "AARR993201XXX", // Día inválido (32)
            "AARR990231XXX", // Día inválido febrero (31)
            "AAAAAA990101XXX" // Demasiadas letras
    })
    void testTaxIdInvalidos(String taxIdInvalido) {
        assertFalse(validator.isValid(taxIdInvalido, context));
    }

    @Test
    void testNullYBlank() {
        assertFalse(validator.isValid(null, context));
        assertFalse(validator.isValid("", context));
        assertFalse(validator.isValid("   ", context));
    }
}