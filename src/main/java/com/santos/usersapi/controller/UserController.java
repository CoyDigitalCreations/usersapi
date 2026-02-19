package com.santos.usersapi.controller;

import com.santos.usersapi.dto.UserRequestDTO;
import com.santos.usersapi.dto.UserResponseDTO;
import com.santos.usersapi.model.User;
import com.santos.usersapi.service.UserService;
import com.santos.usersapi.util.DateTimeUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Endpoints para gestionar usuarios")
public class UserController {

    private final UserService userService;
    private final DateTimeUtil dateTimeUtil;

    @GetMapping
    @Operation(summary = "Obtener lista de usuarios", description = "Retorna todos los usuarios con opcin de ordenamiento y filtrado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente", content = @Content(schema = @Schema(implementation = UserResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Parámetros de filtro inválidos")
    })
    public ResponseEntity<List<UserResponseDTO>> getUsers(
            @Parameter(description = "Campo por el cual ordenar (email, id, name, phone, tax_id, created_at)") @RequestParam(required = false) String sortedBy,

            @Parameter(description = "Filtro en formato: atributo+operador+valor. Ej: name+co+user") @RequestParam(required = false) String filter) {

        List<User> result;

        if (filter != null && !filter.isBlank()) {
            result = userService.getUsersFiltered(filter);
        } else {
            result = userService.getAllUsers();
        }

        if (sortedBy != null && !sortedBy.isBlank()) {
            result = userService.getUsersSorted(sortedBy);
        }

        // Remover contraseñas
        result.forEach(user -> user.setPassword(null));

        List<UserResponseDTO> response = result.stream()
                .map(this::convertToDTO)
                .toList();

        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo usuario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "409", description = "Tax ID ya existe")
    })
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO userRequest) {
        User user = new User();
        user.setEmail(userRequest.getEmail());
        user.setName(userRequest.getName());
        user.setPhone(userRequest.getPhone());
        user.setPassword(userRequest.getPassword());
        user.setTaxId(userRequest.getTaxId());
        user.setAddresses(userRequest.getAddresses());

        User createdUser = userService.createUser(user);
        UserResponseDTO response = convertToDTO(createdUser);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Actualizar un usuario existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario actualizado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<UserResponseDTO> updateUser(
            @Parameter(description = "ID del usuario", required = true, example = "123e4567-e89b-12d3-a456-426614174000") @PathVariable UUID id,
            @RequestBody User user) {

        return userService.updateUser(id, user)
                .map(updatedUser -> {
                    updatedUser.setPassword(null);
                    return ResponseEntity.ok(convertToDTO(updatedUser));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un usuario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Usuario eliminado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        if (userService.deleteUser(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private UserResponseDTO convertToDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setName(user.getName());
        dto.setPhone(user.getPhone());
        dto.setTaxId(user.getTaxId());
        dto.setCreatedAt(dateTimeUtil.toMadagascarTimeZone(user.getCreatedAt()));
        dto.setAddresses(user.getAddresses());
        return dto;
    }
}