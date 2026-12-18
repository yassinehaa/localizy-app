package org.localyzi.api.Repositories;

import org.localyzi.api.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findByEmail(String email);
    User findUserById(Long id);

    @Query(value = "SELECT u FROM User u WHERE u.role != 'CLIENT'")
    List<User> getAllServiceProviders();

}
