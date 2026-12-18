package org.localyzi.api.controller;

import org.localyzi.api.dto.RegisterRequest;
import org.localyzi.api.service.Interfaces.KeycloakService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin("*")

public class UserController {

    private final KeycloakService keycloakService;

    public UserController(KeycloakService keycloakService) {
        this.keycloakService = keycloakService;
    }

    /**
     * Handles the registration of a new MANAGER by an existing MANAGER.
     * This endpoint is restricted to users with the MANAGER role.
     *
     * @param registerRequest The registration request for the new manager.
     * @return A response entity with a success or error message.
     */
    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping("/manager/register")
    public ResponseEntity<?> registerManager(@RequestBody RegisterRequest registerRequest) {
        try {
            if (registerRequest.getEmail() == null ||
                    registerRequest.getPassword() == null || registerRequest.getFirstName() == null ||
                    registerRequest.getLastName() == null) {
                return new ResponseEntity<>(Map.of("error", "All fields are required: email, password, firstName, lastName"),
                        HttpStatus.BAD_REQUEST);
            }

            // Directly assigns the MANAGER role
            String result = keycloakService.registerUserWithRole(
                    registerRequest.getEmail(),
                    registerRequest.getPassword(),
                    registerRequest.getFirstName(),
                    registerRequest.getLastName(),
                    "MANAGER"
            );

            return new ResponseEntity<>(Map.of("message", result), HttpStatus.CREATED);

        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", "Registration failed: " + e.getMessage()),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Handles the registration of a new ADMIN by a MANAGER.
     * This endpoint is restricted to users with the MANAGER role.
     *
     * @param registerRequest The registration request for the new admin.
     * @return A response entity with a success or error message.
     */
    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping("/admin/register")
    public ResponseEntity<?> registerAdmin(@RequestBody RegisterRequest registerRequest) {
        try {
            if (registerRequest.getEmail() == null ||
                    registerRequest.getPassword() == null || registerRequest.getFirstName() == null ||
                    registerRequest.getLastName() == null) {
                return new ResponseEntity<>(Map.of("error", "All fields are required: email, password, firstName, lastName"),
                        HttpStatus.BAD_REQUEST);
            }

            // Directly assigns the ADMIN role
            String result = keycloakService.registerUserWithRole(
                    registerRequest.getEmail(),
                    registerRequest.getPassword(),
                    registerRequest.getFirstName(),
                    registerRequest.getLastName(),
                    "ADMIN"
            );

            return new ResponseEntity<>(Map.of("message", result), HttpStatus.CREATED);

        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", "Registration failed: " + e.getMessage()),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
