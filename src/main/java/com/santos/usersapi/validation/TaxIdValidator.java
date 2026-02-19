package com.santos.usersapi.validation;

import com.santos.usersapi.annotation.ValidTaxId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class TaxIdValidator implements ConstraintValidator<ValidTaxId, String> {

    // RFC Mexicano: 4 letras + 6 números + 3 caracteres alfanuméricos
    // Ejemplo: AARR990101XXX
    private static final String RFC_PATTERN = "^[A-Z&Ñ]{4}[0-9]{6}[A-Z0-9]{3}$";
    private static final Pattern pattern = Pattern.compile(RFC_PATTERN);

    @Override
    public boolean isValid(String taxId, ConstraintValidatorContext context) {
        if (taxId == null || taxId.isBlank()) {
            return false;
        }

        // Validar formato básico
        if (!pattern.matcher(taxId.toUpperCase()).matches()) {
            return false;
        }

        // Validar fecha (los 6 dígitos deben ser una fecha válida)
        String fechaStr = taxId.substring(4, 10);
        try {
            int año = Integer.parseInt(fechaStr.substring(0, 2));
            int mes = Integer.parseInt(fechaStr.substring(2, 4));
            int dia = Integer.parseInt(fechaStr.substring(4, 6));

            if (año < 0 || año > 99) { // Validación adicional
                return false;
            }

            // Validar rango de año (00-99), mes (01-12), día (01-31)
            if (mes < 1 || mes > 12 || dia < 1 || dia > 31) {
                return false;
            }

            // Validar días por mes (simplificado)
            if ((mes == 4 || mes == 6 || mes == 9 || mes == 11) && dia > 30) {
                return false;
            }
            if (mes == 2 && dia > 29) {
                return false;
            }

        } catch (NumberFormatException e) {
            return false;
        }

        return true;
    }
}