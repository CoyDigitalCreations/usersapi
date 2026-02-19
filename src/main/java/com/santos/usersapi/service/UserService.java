package com.santos.usersapi.service;

import com.santos.usersapi.model.Address;
import com.santos.usersapi.model.User;
import com.santos.usersapi.util.DateTimeUtil;
import com.santos.usersapi.util.EncryptionUtil;
import com.santos.usersapi.util.FilterParser;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor // Crea el constructor final
public class UserService {

    private final FilterParser filterParser;
    private final EncryptionUtil encryptionUtil;
    private final DateTimeUtil dateTimeUtil;

    private final List<User> users = new ArrayList<>();

    @PostConstruct
    public void initUsers() {
        User user1 = User.builder()
                .id(UUID.randomUUID())
                .email("user1@mail.com")
                .name("user1")
                .phone("+15555555555")
                .password(encryptPassword("password1"))
                .taxId("AARR990101XXX")
                .createdAt(dateTimeUtil.nowInMadagascar())
                .addresses(List.of(
                        Address.builder()
                                .id(1)
                                .name("workaddress")
                                .street("street No. 1")
                                .countryCode("UK")
                                .build(),
                        Address.builder()
                                .id(2)
                                .name("homeaddress")
                                .street("street No. 2")
                                .countryCode("AU")
                                .build()))
                .build();

        User user2 = User.builder()
                .id(UUID.randomUUID())
                .email("user2@mail.com")
                .name("user2")
                .phone("+525512345678")
                .password(encryptPassword("password2"))
                .taxId("XAXX010101000")
                .createdAt(dateTimeUtil.nowInMadagascar())
                .addresses(List.of())
                .build();

        User user3 = User.builder()
                .id(UUID.randomUUID())
                .email("user3@mail.com")
                .name("user3")
                .phone("+525576543210")
                .password(encryptPassword("password3"))
                .taxId("SAME800101HDF")
                .createdAt(dateTimeUtil.nowInMadagascar())
                .addresses(List.of(
                        Address.builder()
                                .id(3)
                                .name("office")
                                .street("Av. Principal 456")
                                .countryCode("MX")
                                .build()))
                .build();

        users.add(user1);
        users.add(user2);
        users.add(user3);
    }

    // Privado para encriptar contraseñas
    private String encryptPassword(String rawPassword) {
        try {
            String encrypted = encryptionUtil.encrypt(rawPassword);
            System.out.println("Password encrypted successfully"); // DEBUG
            return encrypted;
        } catch (Exception e) {
            System.err.println("Error encrypting password: " + e.getMessage());
            throw new RuntimeException("Error encrypting password", e);
        }
    }

    // Desencriptar en login
    private String decryptPassword(String encryptedPassword) {
        try {
            return encryptionUtil.decrypt(encryptedPassword);
        } catch (Exception e) {
            throw new RuntimeException("Error decrypting password", e);
        }
    }

    public List<User> getAllUsers() {
        return users;
    }

    public Optional<User> getUserById(UUID id) {
        return users.stream().filter(user -> user.getId().equals(id)).findFirst();
    }

    public User createUser(User user) {
        // Validar taxId
        if (taxIdExists(user.getTaxId())) {
            throw new RuntimeException("Tax ID already exists");
        }

        user.setId(UUID.randomUUID());
        user.setCreatedAt(dateTimeUtil.nowInMadagascar());

        // Validar contraseña no sea null
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new RuntimeException("Password cannot be null or empty");
        }

        // Encriptar contraseña
        String encryptedPassword = encryptPassword(user.getPassword());
        System.out.println("=== DEBUG CREATE USER ==="); // Debug para la encriptacion
        System.out.println("Password original: " + user.getPassword());
        System.out.println("Password encriptada: " + encryptedPassword);

        user.setPassword(encryptedPassword);

        users.add(user);

        // Debugear que si se guardo
        System.out.println("Usuario creado con password: " + user.getPassword());

        return user;
    }

    public Optional<User> updateUser(UUID id, User updatedUser) {
        return getUserById(id).map(existingUser -> {
            existingUser.setEmail(updatedUser.getEmail());
            existingUser.setName(updatedUser.getName());
            existingUser.setPhone(updatedUser.getPhone());

            // Encriptar nueva contraseña en caso de ser necesario
            if (updatedUser.getPassword() != null && !updatedUser.getPassword().isBlank()) {
                existingUser.setPassword(encryptPassword(updatedUser.getPassword()));
            }

            existingUser.setTaxId(updatedUser.getTaxId());
            existingUser.setAddresses(updatedUser.getAddresses());
            return existingUser;
        });
    }

    public boolean deleteUser(UUID id) {
        return users.removeIf(user -> user.getId().equals(id));
    }

    public List<User> getUsersSorted(String sortBy) {
        Comparator<User> comparator = switch (sortBy != null ? sortBy : "id") {
            case "email" -> Comparator.comparing(User::getEmail);
            case "name" -> Comparator.comparing(User::getName);
            case "phone" -> Comparator.comparing(User::getPhone);
            case "tax_id" -> Comparator.comparing(User::getTaxId);
            case "created_at" -> Comparator.comparing(User::getCreatedAt);
            default -> Comparator.comparing(User::getId);
        };

        return users.stream()
                .sorted(comparator)
                .toList();
    }

    public List<User> getUsersFiltered(String filter) {
        FilterParser.FilterCriteria criteria = filterParser.parse(filter);

        return users.stream()
                .filter(user -> evaluateFilter(user, criteria))
                .toList();
    }

    private boolean evaluateFilter(User user, FilterParser.FilterCriteria criteria) {
        String attribute = criteria.getAttribute();
        String operator = criteria.getOperator();
        String value = criteria.getValue();

        String userValue = getUserAttributeValue(user, attribute);

        if (userValue == null)
            return false;

        return switch (operator) {
            case "eq" -> userValue.equals(value);
            case "co" -> userValue.contains(value);
            case "sw" -> userValue.startsWith(value);
            case "ew" -> userValue.endsWith(value);
            default -> false;
        };
    }

    private String getUserAttributeValue(User user, String attribute) {
        return switch (attribute) {
            case "email" -> user.getEmail();
            case "id" -> user.getId().toString();
            case "name" -> user.getName();
            case "phone" -> user.getPhone();
            case "tax_id" -> user.getTaxId();
            case "created_at" -> user.getCreatedAt().toString();
            default -> null;
        };
    }

    public boolean taxIdExists(String taxId) {
        return users.stream()
                .anyMatch(user -> user.getTaxId().equals(taxId));
    }

    public Optional<User> authenticate(String taxId, String password) {
        return users.stream()
                .filter(user -> user.getTaxId().equals(taxId))
                .findFirst()
                .flatMap(user -> {
                    try {
                        System.out.println("=== DEBUG LOGIN ===");
                        System.out.println("TaxID encontrado: " + user.getTaxId());
                        System.out.println("Password en BD (encriptado): " + user.getPassword());

                        String decryptedPassword = decryptPassword(user.getPassword());
                        System.out.println("Password desencriptado: " + decryptedPassword);
                        System.out.println("Password recibido: " + password);
                        System.out.println("Coinciden: " + decryptedPassword.equals(password));

                        if (decryptedPassword.equals(password)) {
                            return Optional.of(copyUserWithoutPassword(user));
                        }
                    } catch (Exception e) {
                        System.err.println("Error decrypting password: " + e.getMessage());
                    }
                    return Optional.empty();
                });
    }

    // Usuario sin contraseña copiado
    private User copyUserWithoutPassword(User original) {
        User copy = new User();
        copy.setId(original.getId());
        copy.setEmail(original.getEmail());
        copy.setName(original.getName());
        copy.setPhone(original.getPhone());
        copy.setPassword(null);
        copy.setTaxId(original.getTaxId());
        copy.setCreatedAt(original.getCreatedAt());
        copy.setAddresses(original.getAddresses());
        return copy;
    }
}