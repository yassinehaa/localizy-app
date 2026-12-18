package org.localyzi.api.service.Impl;


import org.localyzi.api.service.Interfaces.KeycloakService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class KeycloakAuthServiceImpl implements KeycloakService {

    @Value("${keycloak.auth-server-url}")
    private String keycloakServerUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.admin-client-id}")
    private String adminClientId;

    @Value("${keycloak.admin-username}")
    private String adminUsername;

    @Value("${keycloak.admin-password}")
    private String adminPassword;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    private final RestTemplate restTemplate = new RestTemplate();

    private final UserSyncServiceImpl userSyncService;

    public KeycloakAuthServiceImpl(UserSyncServiceImpl userSyncService) {
        this.userSyncService = userSyncService;
    }

    @Override
    public String registerUser(String email, String password, String firstName, String lastName) {

        String adminToken = getAdminToken();

        // 1. Create user
        String createUserUrl = keycloakServerUrl + "/admin/realms/" + realm + "/users";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(adminToken);

        Map<String, Object> userRequest = Map.of(
                "username", email,
                "email", email,
                "firstName", firstName,
                "lastName", lastName,
                "enabled", true,
                "credentials", List.of(Map.of(
                        "type", "password",
                        "value", password,
                        "temporary", false
                ))
        );

        HttpEntity<Map<String, Object>> createEntity =
                new HttpEntity<>(userRequest, headers);

        ResponseEntity<Void> createResponse =
                restTemplate.postForEntity(createUserUrl, createEntity, Void.class);

        if (createResponse.getStatusCode() != HttpStatus.CREATED) {
            throw new RuntimeException("User creation failed");
        }

        // 2. Get created user ID
        String getUsersUrl = keycloakServerUrl +
                "/admin/realms/" + realm +
                "/users?username=" + email;

        HttpEntity<Void> getEntity = new HttpEntity<>(headers);

        ResponseEntity<List> usersResponse =
                restTemplate.exchange(getUsersUrl, HttpMethod.GET, getEntity, List.class);

        Map user = (Map) usersResponse.getBody().get(0);
        String userId = (String) user.get("id");

        // 3. Get CLIENT realm role
        String roleUrl = keycloakServerUrl +
                "/admin/realms/" + realm +
                "/roles/CLIENT";

        ResponseEntity<Map> roleResponse =
                restTemplate.exchange(roleUrl, HttpMethod.GET, getEntity, Map.class);

        Map<String, Object> role = roleResponse.getBody();

        // 4. Assign CLIENT role to user
        String assignRoleUrl = keycloakServerUrl +
                "/admin/realms/" + realm +
                "/users/" + userId +
                "/role-mappings/realm";

        HttpEntity<List<Map<String, Object>>> assignEntity =
                new HttpEntity<>(List.of(role), headers);

        restTemplate.postForEntity(assignRoleUrl, assignEntity, Void.class);

        // Sync user to MySQL database (without password) with default CLIENT role
        userSyncService.syncUserFromKeycloak(userId, email, firstName, lastName, "CLIENT");

        return "user Created";
    }


    @Override
    public String registerUserWithRole(String email, String password, String firstName, String lastName, String role) {
        String adminToken = getAdminToken();

        // Create user
        String url = keycloakServerUrl + "/admin/realms/" + realm + "/users";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(adminToken);

        Map<String, Object> userRequest = Map.of(
                "username", email,
                "email", email,
                "firstName", firstName,
                "lastName", lastName,
                "enabled", true,
                "credentials", java.util.List.of(Map.of(
                        "type", "password",
                        "value", password,
                        "temporary", false)));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(userRequest, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

        if (response.getStatusCode() != HttpStatus.CREATED) {
            throw new RuntimeException("Failed to register user: " + response.getStatusCode());
        }

        // Get user ID
        String userId = extractUserIdFromResponse(response.getBody(), email);

        // Assign role to user
        assignRoleToUser(userId, role, adminToken);

        // Sync user to MySQL database (without password)
        userSyncService.syncUserFromKeycloak(userId, email, firstName, lastName, role);

        return "User registered successfully with role: " + role;
    }

    private String extractUserIdFromResponse(String responseBody, String username) {
        // Keycloak returns empty response with Location header containing user ID
        // For simplicity, we'll search for the user by username
        String adminToken = getAdminToken();
        String searchUrl = keycloakServerUrl + "/admin/realms/" + realm + "/users?username=" + username;

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<Map[]> searchResponse = restTemplate.exchange(
                searchUrl, HttpMethod.GET, entity, Map[].class);

        if (searchResponse.getStatusCode() == HttpStatus.OK && searchResponse.getBody().length > 0) {
            return (String) searchResponse.getBody()[0].get("id");
        }

        throw new RuntimeException("Could not extract user ID");
    }

    private void assignRoleToUser(String userId, String roleName, String adminToken) {
        // Get role by name
        String roleUrl = keycloakServerUrl + "/admin/realms/" + realm + "/roles/" + roleName;

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> roleResponse = restTemplate.exchange(
                roleUrl, HttpMethod.GET, entity, Map.class);

        if (roleResponse.getStatusCode() != HttpStatus.OK) {
            throw new RuntimeException("Role not found: " + roleName);
        }

        Map<String, Object> role = roleResponse.getBody();

        // Assign role to user
        String assignUrl = keycloakServerUrl + "/admin/realms/" + realm + "/users/" + userId + "/role-mappings/realm";

        HttpEntity<Map[]> assignEntity = new HttpEntity<>(new Map[] { role }, headers);

        ResponseEntity<Void> assignResponse = restTemplate.exchange(
                assignUrl, HttpMethod.POST, assignEntity, Void.class);

        if (assignResponse.getStatusCode() != HttpStatus.NO_CONTENT) {
            throw new RuntimeException("Failed to assign role: " + roleName);
        }
    }

    @Override
    public String getAdminToken() {
        String url = keycloakServerUrl + "/realms/master/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", adminClientId);
        body.add("username", adminUsername);
        body.add("password", adminPassword);

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            return (String) response.getBody().get("access_token");
        } else {
            throw new RuntimeException("Failed to get admin token");
        }
    }

    @Override
    public Map<String, Object> authenticateUser(String username, String password) {
        String url = keycloakServerUrl + "/realms/" + realm + "/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", clientId);
        body.add("username", username);
        body.add("password", password);

        if (clientSecret != null && !clientSecret.isEmpty()) {
            body.add("client_secret", clientSecret);
        }

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            Map<String, Object> responseBody = new HashMap<>(response.getBody());

            try {
                // Extract roles from access_token
                String accessToken = (String) responseBody.get("access_token");
                if (accessToken != null) {
                    String[] parts = accessToken.split("\\.");
                    if (parts.length > 1) {
                        String payload = new String(Base64.getUrlDecoder().decode(parts[1]));
                        ObjectMapper mapper = new ObjectMapper();
                        Map<String, Object> claims = mapper.readValue(payload, Map.class);

                        Map<String, Object> realmAccess = (Map<String, Object>) claims.get("realm_access");
                        if (realmAccess != null && realmAccess.containsKey("roles")) {
                            responseBody.put("roles", realmAccess.get("roles"));
                        }
                    }
                }
            } catch (Exception e) {
                // Return response without roles if extraction fails
                System.err.println("Failed to extract roles from token: " + e.getMessage());
            }

            return responseBody;
        } else {
            throw new RuntimeException("Authentication failed: " + response.getStatusCode());
        }
    }

    /**
     * Updates a user's password in Keycloak.
     * @param userEmail The email of the user whose password needs to be updated.
     * @param newPassword The new password for the user.
     */
    @Override
    public void updatePassword(String userEmail, String newPassword) {
        String adminToken = getAdminToken();

        // 1. Get the user ID from Keycloak using their email
        String searchUserUrl = keycloakServerUrl + "/admin/realms/" + realm + "/users?email=" + userEmail;
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<Void> searchEntity = new HttpEntity<>(headers);

        ResponseEntity<List> searchResponse = restTemplate.exchange(searchUserUrl, HttpMethod.GET, searchEntity, List.class);

        if (searchResponse.getStatusCode() != HttpStatus.OK || searchResponse.getBody().isEmpty()) {
            throw new RuntimeException("User not found in Keycloak: " + userEmail);
        }

        Map<String, Object> user = (Map<String, Object>) searchResponse.getBody().get(0);
        String userId = (String) user.get("id");

        // 2. Update the user's password using the Keycloak Admin API
        String updateUserCredentialsUrl = keycloakServerUrl + "/admin/realms/" + realm + "/users/" + userId + "/reset-password";

        Map<String, Object> credential = Map.of(
                "type", "password",
                "value", newPassword,
                "temporary", false // Set to true if the user should be forced to change password on first login
        );

        HttpHeaders updateHeaders = new HttpHeaders();
        updateHeaders.setBearerAuth(adminToken);
        updateHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> updateEntity = new HttpEntity<>(credential, updateHeaders);

        ResponseEntity<Void> updateResponse = restTemplate.exchange(
                updateUserCredentialsUrl,
                HttpMethod.PUT,
                updateEntity,
                Void.class
        );

        if (updateResponse.getStatusCode() != HttpStatus.NO_CONTENT) {
            throw new RuntimeException("Failed to update password in Keycloak for user: " + userEmail);
        }
        // Log successful password update if needed, but avoid logging the password itself
        System.out.println("Password updated successfully in Keycloak for user: " + userEmail);
    }
}