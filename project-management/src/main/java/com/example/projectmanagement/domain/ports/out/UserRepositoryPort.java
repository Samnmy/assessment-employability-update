package com.example.projectmanagement.domain.ports.out;

import com.example.projectmanagement.domain.model.User;
import java.util.Optional;
import java.util.UUID;

public interface UserRepositoryPort {
    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByUsername(String username); // For security

    Optional<User> findByEmail(String email);
}
