package com.jobzey.auth.service;
import java.util.Optional;
import java.util.UUID;
import com.jobzey.auth.entity.AuthUserEntity;

public interface AuthUserService {

    AuthUserEntity registerUser(String email, String rawPassword);

    Optional<AuthUserEntity> findByEmail(String email);

    void updateLastLogin(UUID userId);

    Optional<AuthUserEntity> findById(UUID userId);
}
