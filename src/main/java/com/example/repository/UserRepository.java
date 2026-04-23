package com.example.repository;

import java.util.Optional;

public interface UserRepository {

    boolean existsByUsername(String username);

    void save(String username, String passwordHash);

    Optional<String> findPasswordHashByUsername(String username);
}
