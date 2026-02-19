package com.santos.usersapi.validation;

import com.santos.usersapi.annotation.UniqueTaxId;
import com.santos.usersapi.service.UserService;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UniqueTaxIdValidator implements ConstraintValidator<UniqueTaxId, String> {

    private final UserService userService;

    @Override
    public boolean isValid(String taxId, ConstraintValidatorContext context) {
        if (taxId == null || taxId.isBlank()) {
            return true; // @NotNull se encargará de esto
        }

        return !userService.taxIdExists(taxId);
    }
}