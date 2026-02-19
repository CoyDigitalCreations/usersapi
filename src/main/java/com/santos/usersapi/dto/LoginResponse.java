package com.santos.usersapi.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private String message;
    private UserResponseDTO user;
}