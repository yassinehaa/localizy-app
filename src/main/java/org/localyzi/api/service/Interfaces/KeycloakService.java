package org.localyzi.api.service.Interfaces;

import java.util.Map;

public interface KeycloakService {
    String registerUser(String email, String password, String firstName, String lastName);
    String registerUserWithRole(String email, String password, String firstName, String lastName, String role);
    String getAdminToken();
    Map<String, Object> authenticateUser(String email, String password);

    void updatePassword(String userEmail, String newPassword);
}