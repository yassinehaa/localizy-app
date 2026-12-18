package org.localyzi.api.service.Interfaces;

import org.localyzi.api.dto.UserDTO;

public interface UserPersonalDataService {
    UserDTO getCurrentUser();

    UserDTO update(Long id, UserDTO dto);

    UserDTO updateUserByEmail(String email, UserDTO dto);

    void delete(Long id);
}
