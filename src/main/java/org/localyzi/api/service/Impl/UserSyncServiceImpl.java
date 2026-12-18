package org.localyzi.api.service.Impl;



import org.localyzi.api.Model.Role;
import org.localyzi.api.Model.User;
import org.localyzi.api.Repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserSyncServiceImpl {

    final private UserRepository userRepository;

    public UserSyncServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void syncUserFromKeycloak(String keycloakUserId, String email,
                                     String firstName, String lastName, String role) {

        // Check if user already exists
        List<User> existingUsers = userRepository.findByEmail(email);

        if (existingUsers.isEmpty()) {
            // Create new user
            User newUser = new User();
            newUser.setKeycloakUserId(keycloakUserId);
            newUser.setName(firstName + " " + lastName);
            newUser.setEmail(email);
            newUser.setCreatedAt(LocalDateTime.now());
            newUser.setRole(Role.valueOf(role.toUpperCase()));

            userRepository.save(newUser);
        } else {
            // Update existing user with Keycloak ID if not set
            User existingUser = existingUsers.get(0);
            if (existingUser.getKeycloakUserId() == null) {
                existingUser.setKeycloakUserId(keycloakUserId);
                userRepository.save(existingUser);
            }
        }
    }
}