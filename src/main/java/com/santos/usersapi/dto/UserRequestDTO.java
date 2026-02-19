package com.santos.usersapi.dto;

import com.santos.usersapi.annotation.ValidPhone;
import com.santos.usersapi.annotation.ValidTaxId;
import com.santos.usersapi.annotation.UniqueTaxId;
import com.santos.usersapi.model.Address;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class UserRequestDTO {

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Formato de email inválido")
    private String email;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    private String name;

    @NotBlank(message = "El teléfono es obligatorio")
    @ValidPhone
    private String phone;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    private String password;

    @NotBlank(message = "El tax_id es obligatorio")
    @ValidTaxId
    @UniqueTaxId
    private String taxId;

    private List<Address> addresses;
}