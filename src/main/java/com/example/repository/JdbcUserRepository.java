package com.example.repository;

import java.util.Optional;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcUserRepository implements UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean existsByUsername(String username) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM app_user WHERE username = ?", Integer.class, username);
        return count != null && count > 0;
    }

    @Override
    public void save(String username, String passwordHash) {
        jdbcTemplate.update("INSERT INTO app_user (username, password_hash) VALUES (?, ?)", username, passwordHash);
    }

    @Override
    public Optional<String> findPasswordHashByUsername(String username) {
        try {
            String hash = jdbcTemplate.queryForObject(
                    "SELECT password_hash FROM app_user WHERE username = ?", String.class, username);
            return Optional.ofNullable(hash);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }
}
