package org.localyzi.api.controller;


import org.localyzi.api.dto.LoginRequest;
import org.localyzi.api.dto.RegisterRequest;
import org.localyzi.api.service.Interfaces.KeycloakService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin("*")
public class AuthController {

    private final KeycloakService keycloakService;

    public AuthController(KeycloakService keycloakService) {
        this.keycloakService = keycloakService;
    }

    /**
     * Handles user registration.
     * It prevents self-registration with roles like MANAGER or ADMIN.
     *
     * @param registerRequest The registration request containing user details.
     * @return A response entity with a success or error message.
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest registerRequest) {
        try {
            // Basic validation for required fields
            if (registerRequest.getEmail() == null ||
                    registerRequest.getPassword() == null || registerRequest.getFirstName() == null ||
                    registerRequest.getLastName() == null) {
                return new ResponseEntity<>(Map.of("error", "All fields are required: email, password, firstName, lastName"),
                        HttpStatus.BAD_REQUEST);
            }

            String result;
            if (registerRequest.getAccountType() != null && !registerRequest.getAccountType().trim().isEmpty()) {
                String role = registerRequest.getAccountType().toUpperCase();
                // Security check: Prevent users from assigning themselves MANAGER or ADMIN roles.
                if (role.equals("MANAGER") || role.equals("ADMIN")) {
                    return new ResponseEntity<>(Map.of("error", "You are not allowed to create a user with role " + role),
                            HttpStatus.FORBIDDEN);
                }
                // Register with the specified role (e.g., BARBER)
                result = keycloakService.registerUserWithRole(
                        registerRequest.getEmail(),
                        registerRequest.getPassword(),
                        registerRequest.getFirstName(),
                        registerRequest.getLastName(),
                        role
                );
            } else {
                // Register without a specific role (default behavior)
                result = keycloakService.registerUser(
                        registerRequest.getEmail(),
                        registerRequest.getPassword(),
                        registerRequest.getFirstName(),
                        registerRequest.getLastName()
                );
            }

            return new ResponseEntity<>(Map.of("message", result), HttpStatus.CREATED);

        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", "Registration failed: " + e.getMessage()),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            if (loginRequest.getEmail() == null || loginRequest.getPassword() == null) {
                return new ResponseEntity<>(Map.of("error", "Username and password are required"),
                        HttpStatus.BAD_REQUEST);
            }

            Map<String, Object> authResponse = keycloakService.authenticateUser(
                    loginRequest.getEmail(), loginRequest.getPassword());
            return new ResponseEntity<>(authResponse, HttpStatus.OK);

        } catch (RuntimeException e) {
            return new ResponseEntity<>(Map.of("error", "Authentication failed: " + e.getMessage()),
                    HttpStatus.UNAUTHORIZED);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", "Internal server error"),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshToken(@RequestBody Map<String, String> refreshRequest) {
        try {
            String refreshToken = refreshRequest.get("refresh_token");

            if (refreshToken == null) {
                return new ResponseEntity<>(Map.of("error", "Refresh token is required"),
                        HttpStatus.BAD_REQUEST);
            }

            return new ResponseEntity<>(Map.of("error", "Token refresh not implemented yet"),
                    HttpStatus.NOT_IMPLEMENTED);

        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", "Token refresh failed"),
                    HttpStatus.UNAUTHORIZED);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestBody Map<String, String> logoutRequest) {
        try {
            String refreshToken = logoutRequest.get("refresh_token");

            if (refreshToken == null) {
                return new ResponseEntity<>(Map.of("error", "Refresh token is required"),
                        HttpStatus.BAD_REQUEST);
            }

            // TODO: Implement logout logic with Keycloak
            return new ResponseEntity<>(Map.of("message", "Logout successful"),
                    HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", "Logout failed"),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PreAuthorize("hasRole('CLIENT')")
    @GetMapping("/test")
    public String test(){
        return "test";
    }
}