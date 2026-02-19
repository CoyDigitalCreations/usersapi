package com.santos.usersapi.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.santos.usersapi.config.DateTimeConfig;
import com.santos.usersapi.model.Address;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Schema(description = "Respuesta de usuario (sin contraseña)")
public class UserResponseDTO {

    @Schema(description = "ID único del usuario", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Correo electrónico", example = "usuario@mail.com")
    private String email;

    @Schema(description = "Nombre completo", example = "Juan Pérez")
    private String name;

    @Schema(description = "Número de teléfono", example = "+525512345678")
    private String phone;

    @Schema(description = "RFC (tax_id)", example = "AARR990101XXX")
    private String taxId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateTimeConfig.MADAGASCAR_DATE_TIME_FORMAT)
    @Schema(description = "Fecha de creación en zona horaria de Madagascar", example = "17-02-2026 14:30")
    private LocalDateTime createdAt;

    @Schema(description = "Lista de direcciones del usuario")
    private List<Address> addresses;
}