package com.santos.usersapi.controller;

import com.santos.usersapi.dto.UserRequestDTO;
import com.santos.usersapi.model.User;
import com.santos.usersapi.service.UserService;
import com.santos.usersapi.util.DateTimeUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean; // ← NUEVO import
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean // ← Reemplazar @MockBean por @MockitoBean
        private UserService userService;

        @MockitoBean // ← Reemplazar @MockBean por @MockitoBean
        private DateTimeUtil dateTimeUtil;

        @Autowired
        private ObjectMapper objectMapper;

        @Test
        void testGetAllUsers() throws Exception {
                User user1 = User.builder()
                                .id(UUID.randomUUID())
                                .email("user1@mail.com")
                                .name("User 1")
                                .build();

                User user2 = User.builder()
                                .id(UUID.randomUUID())
                                .email("user2@mail.com")
                                .name("User 2")
                                .build();

                when(userService.getAllUsers()).thenReturn(Arrays.asList(user1, user2));

                mockMvc.perform(get("/users"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].email").value("user1@mail.com"))
                                .andExpect(jsonPath("$[1].email").value("user2@mail.com"));
        }

        @SuppressWarnings("null")
        @Test
        void testCreateUser() throws Exception {
                UserRequestDTO request = new UserRequestDTO();
                request.setEmail("test@mail.com");
                request.setName("Test User");
                request.setPhone("+525551234567");
                request.setPassword("password123");
                request.setTaxId("TEST990101XXX");

                User createdUser = User.builder()
                                .id(UUID.randomUUID())
                                .email("test@mail.com")
                                .name("Test User")
                                .phone("+525551234567")
                                .taxId("TEST990101XXX")
                                .createdAt(LocalDateTime.now())
                                .build();

                when(userService.createUser(any(User.class))).thenReturn(createdUser);
                when(dateTimeUtil.toMadagascarTimeZone(any())).thenReturn(LocalDateTime.now());

                mockMvc.perform(post("/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.email").value("test@mail.com"))
                                .andExpect(jsonPath("$.taxId").value("TEST990101XXX"));
        }
}