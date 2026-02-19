package com.santos.usersapi.controller;

import com.santos.usersapi.dto.LoginRequest;
import com.santos.usersapi.dto.LoginResponse;
import com.santos.usersapi.dto.UserResponseDTO;
import com.santos.usersapi.model.User;
import com.santos.usersapi.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/login")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Endpoints para autenticación de usuarios")
public class LoginController {

    private final UserService userService;

    @PostMapping
    @Operation(summary = "Autenticar usuario", description = "Login usando tax_id como username y contraseña")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login exitoso", content = @Content(schema = @Schema(implementation = LoginResponse.class))),
            @ApiResponse(responseCode = "401", description = "Credenciales inválidas")
    })
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        return userService.authenticate(loginRequest.getTaxId(), loginRequest.getPassword())
                .map(user -> {
                    UserResponseDTO userDTO = convertToDTO(user);
                    LoginResponse response = new LoginResponse();
                    response.setToken("jwt-token-example"); // En producción usar JWT real
                    response.setMessage("Login exitoso");
                    response.setUser(userDTO);
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.status(401).body(createErrorResponse()));
    }

    private LoginResponse createErrorResponse() {
        LoginResponse response = new LoginResponse();
        response.setMessage("Credenciales inválidas");
        return response;
    }

    private UserResponseDTO convertToDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setName(user.getName());
        dto.setPhone(user.getPhone());
        dto.setTaxId(user.getTaxId());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setAddresses(user.getAddresses());
        return dto;
    }
}