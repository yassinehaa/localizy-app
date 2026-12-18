package org.localyzi.api.service.Impl;

import org.localyzi.api.Mappers.UserMapper;
import org.localyzi.api.Model.User;
import org.localyzi.api.Repositories.UserRepository;
import org.localyzi.api.Utils.JwtUtils;
import org.localyzi.api.dto.UserDTO;
import org.localyzi.api.service.Interfaces.UserPersonalDataService;
import org.springframework.stereotype.Service;
import org.localyzi.api.service.Interfaces.KeycloakService; // Import KeycloakService

@Service
public class UserPersonalDataServiceImpl implements UserPersonalDataService {

    private final UserRepository repository;
    private final JwtUtils jwtUtils;
    private final UserMapper mapper;
    private final KeycloakService keycloakService; // Inject KeycloakService

    // Update constructor to include KeycloakService
    public UserPersonalDataServiceImpl(UserRepository repository, JwtUtils jwtUtils, UserMapper mapper, KeycloakService keycloakService) {
        this.repository = repository;
        this.jwtUtils = jwtUtils;
        this.mapper = mapper;
        this.keycloakService = keycloakService; // Initialize KeycloakService
    }

    @Override
    public UserDTO getCurrentUser() {
        return new UserDTO();
    }

    @Override
    public UserDTO update(Long id, UserDTO dto) {
        User user = repository.findById(id).orElseThrow(
                () -> new RuntimeException("user not found"));

        // Security: Only allow users to update their own data
        String currentUserEmail = jwtUtils.getCurrentUserEmail();
        if (!user.getEmail().equals(currentUserEmail)) {
            throw new RuntimeException("Access denied: You can only update your own data");
        }

        user.setName(dto.getName());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setProfileImage(dto.getProfileImage());
        user.setAbout(dto.getAbout());
        user.setLocation(dto.getLocation());
        user.setServices(dto.getServices());
        user.setResauxLink(dto.getResauxLink());
        user.setExperience(dto.getExperience());

        // Check if a new password is provided and update in Keycloak
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            // Call Keycloak service to update the password
            keycloakService.updatePassword(currentUserEmail, dto.getPassword());
            // Note: We don't save the password in our local database, as Keycloak handles authentication.
        }

        User savedUser = repository.save(user);
        return mapper.toDTO(savedUser);
    }

    @Override
    public UserDTO updateUserByEmail(String email, UserDTO dto){
        return new UserDTO();
    }

    @Override
    public void delete(Long id){

    }
}
