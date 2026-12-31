package com.jobzey.auth.service;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import com.jobzey.auth.enums.AuthErrorCodeEnum;
import com.jobzey.auth.exceptions.EmailAlreadyExistsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.jobzey.auth.entity.AuthUserEntity;
import com.jobzey.auth.enums.UserStatusEnum;
import com.jobzey.auth.repository.AuthUserRepository;

@Service
@Transactional
public class AuthUserServiceImpl implements AuthUserService {
    private final AuthUserRepository authUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthUserServiceImpl(AuthUserRepository authUserRepository, PasswordEncoder passwordEncoder) {
        this.authUserRepository = authUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public AuthUserEntity registerUser(String email, String rawPassword) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (authUserRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException(AuthErrorCodeEnum.EMAIL_ALREADY_EXISTS, "Email already registered");
        }
        AuthUserEntity user = new AuthUserEntity();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRoles(List.of("USER"));
        user.setStatus(UserStatusEnum.PENDING_VERIFICATION);
        return authUserRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AuthUserEntity> findByEmail(String email) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        return authUserRepository.findByEmail(normalizedEmail);
    }

    @Override
    public void updateLastLogin(UUID userId) {
        AuthUserEntity user = authUserRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setLastLoginAt(OffsetDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AuthUserEntity> findById(UUID userId) {
        return authUserRepository.findById(userId);
    }
}
