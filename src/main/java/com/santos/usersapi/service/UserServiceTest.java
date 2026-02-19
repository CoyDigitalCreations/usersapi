package com.santos.usersapi.service;

import com.santos.usersapi.model.User;
import com.santos.usersapi.util.DateTimeUtil;
import com.santos.usersapi.util.EncryptionUtil;
import com.santos.usersapi.util.FilterParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private FilterParser filterParser;

    @Mock
    private EncryptionUtil encryptionUtil;

    @Mock
    private DateTimeUtil dateTimeUtil;

    @InjectMocks
    private UserService userService;

    private User usuarioPrueba;
    private UUID userId;

    @BeforeEach
    void setUp() throws Exception {
        // Configurar mocks básicos
        when(dateTimeUtil.nowInMadagascar()).thenReturn(LocalDateTime.now());
        when(encryptionUtil.encrypt(anyString())).thenReturn("password_encriptado");

        userId = UUID.randomUUID();
        usuarioPrueba = User.builder()
                .id(userId)
                .email("test@mail.com")
                .name("Test User")
                .phone("+525551234567")
                .password("password123")
                .taxId("TEST990101XXX")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testCreateUser() throws Exception {
        // Configurar
        when(encryptionUtil.encrypt("password123")).thenReturn("password_encriptado");

        // Ejecutar
        User creado = userService.createUser(usuarioPrueba);

        // Verificar
        assertNotNull(creado.getId());
        assertEquals("password_encriptado", creado.getPassword());
        verify(encryptionUtil).encrypt("password123");
    }

    @Test
    void testCreateUserTaxIdDuplicado() {
        // Crear primer usuario
        userService.createUser(usuarioPrueba);

        // Intentar crear segundo con mismo taxId
        User duplicado = User.builder()
                .email("otro@mail.com")
                .name("Otro User")
                .phone("+525598765432")
                .password("password456")
                .taxId("TEST990101XXX") // Mismo taxId
                .build();

        // Verificar que lanza excepción
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userService.createUser(duplicado));
        assertEquals("Tax ID already exists", exception.getMessage());
    }

    @Test
    void testGetAllUsers() {
        userService.createUser(usuarioPrueba);

        List<User> users = userService.getAllUsers();

        assertFalse(users.isEmpty());
        assertEquals(3, users.size()); // 2 precargados + 1 nuevo
    }

    @Test
    void testGetUserById() {
        userService.createUser(usuarioPrueba);

        Optional<User> encontrado = userService.getUserById(userId);

        assertTrue(encontrado.isPresent());
        assertEquals(usuarioPrueba.getEmail(), encontrado.get().getEmail());
    }

    @Test
    void testGetUserByIdNoExistente() {
        Optional<User> encontrado = userService.getUserById(UUID.randomUUID());
        assertFalse(encontrado.isPresent());
    }

    @Test
    void testUpdateUser() throws Exception {
        userService.createUser(usuarioPrueba);

        User actualizacion = new User();
        actualizacion.setName("Nombre Actualizado");
        actualizacion.setPhone("+525599887766");

        Optional<User> actualizado = userService.updateUser(userId, actualizacion);

        assertTrue(actualizado.isPresent());
        assertEquals("Nombre Actualizado", actualizado.get().getName());
        assertEquals("+525599887766", actualizado.get().getPhone());
    }

    @Test
    void testDeleteUser() {
        userService.createUser(usuarioPrueba);

        boolean eliminado = userService.deleteUser(userId);

        assertTrue(eliminado);
        assertFalse(userService.getUserById(userId).isPresent());
    }

    @Test
    void testAuthenticateSuccess() throws Exception {
        // Configurar
        when(encryptionUtil.decrypt("password_encriptado")).thenReturn("password123");

        userService.createUser(usuarioPrueba);

        // Ejecutar
        Optional<User> autenticado = userService.authenticate("TEST990101XXX", "password123");

        // Verificar
        assertTrue(autenticado.isPresent());
        assertNull(autenticado.get().getPassword()); // Password debe ser null
    }

    @Test
    void testAuthenticateFailureWrongPassword() throws Exception {
        when(encryptionUtil.decrypt("password_encriptado")).thenReturn("password123");

        userService.createUser(usuarioPrueba);

        Optional<User> autenticado = userService.authenticate("TEST990101XXX", "wrongpassword");

        assertFalse(autenticado.isPresent());
    }

    @Test
    void testAuthenticateUserNotFound() {
        Optional<User> autenticado = userService.authenticate("NOEXISTE", "password123");
        assertFalse(autenticado.isPresent());
    }

    @Test
    void testGetUsersSorted() {
        // Crear varios usuarios con diferentes emails
        User user1 = User.builder().email("b@mail.com").name("B").taxId("B111").build();
        User user2 = User.builder().email("a@mail.com").name("A").taxId("A111").build();
        User user3 = User.builder().email("c@mail.com").name("C").taxId("C111").build();

        userService.createUser(user1);
        userService.createUser(user2);
        userService.createUser(user3);

        List<User> sorted = userService.getUsersSorted("email");

        assertEquals("a@mail.com", sorted.get(0).getEmail());
        assertEquals("b@mail.com", sorted.get(1).getEmail());
        assertEquals("c@mail.com", sorted.get(2).getEmail());
    }

    @Test
    void testTaxIdExists() {
        userService.createUser(usuarioPrueba);

        assertTrue(userService.taxIdExists("TEST990101XXX"));
        assertFalse(userService.taxIdExists("NOEXISTE"));
    }
}