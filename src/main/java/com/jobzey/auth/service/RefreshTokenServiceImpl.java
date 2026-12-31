package com.jobzey.auth.service;
import org.springframework.stereotype.Service;
import com.jobzey.auth.entity.AuthUserEntity;
import com.jobzey.auth.entity.RefreshTokenEntity;
import com.jobzey.auth.repository.RefreshTokenRepository;
import org.springframework.transaction.annotation.Transactional;

import java.net.InetAddress;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenServiceImpl(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    public String generateRefreshToken() {
        byte[] randomBytes = new byte[64];
        new java.security.SecureRandom().nextBytes(randomBytes);
        return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    @Override
    public String hashRefreshToken(String rawToken) {
        try {
            java.security.MessageDigest digest =java.security.MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(rawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(hashBytes);
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    @Override
    public RefreshTokenEntity saveRefreshToken(AuthUserEntity user,String rawToken,UUID sessionId,InetAddress ipAddress,String userAgent) {
        OffsetDateTime now = OffsetDateTime.now();
        RefreshTokenEntity refreshToken = new RefreshTokenEntity();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(hashRefreshToken(rawToken));
        refreshToken.setSessionId(sessionId);
        refreshToken.setIpAddress(ipAddress);
        refreshToken.setUserAgent(userAgent);
        refreshToken.setExpiresAt(now.plusDays(7));
        refreshToken.setSessionExpiresAt(now.plusDays(30));
        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public Optional<RefreshTokenEntity> findByToken(String rawToken) {
        String tokenHash = hashRefreshToken(rawToken);
        return refreshTokenRepository.findByTokenHash(tokenHash);
    }

    @Override
    @Transactional
    public void revokeSession(UUID sessionId) {
        List<RefreshTokenEntity> tokens =refreshTokenRepository.findAllBySessionId(sessionId);
        OffsetDateTime now = OffsetDateTime.now();
        for (RefreshTokenEntity token : tokens) {
            if (token.getRevokedAt() == null) {
                token.setRevokedAt(now);
            }
        }
        refreshTokenRepository.saveAll(tokens);
    }

    @Override
    public boolean isTokenValid(RefreshTokenEntity token) {
        OffsetDateTime now = OffsetDateTime.now();
        return token.getRevokedAt() == null
                && token.getExpiresAt().isAfter(now)
                && token.getSessionExpiresAt().isAfter(now);
    }

    @Override
    public void revokeToken(RefreshTokenEntity token) {
        if (token.getRevokedAt() == null) {
            token.setRevokedAt(OffsetDateTime.now());
            refreshTokenRepository.save(token);
        }
    }

    @Override
    public RefreshTokenEntity rotateRefreshToken(AuthUserEntity user,String rawToken,UUID sessionId,InetAddress ipAddress,String userAgent,OffsetDateTime sessionExpiresAt) {
        RefreshTokenEntity refreshToken = new RefreshTokenEntity();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(hashRefreshToken(rawToken));
        refreshToken.setSessionId(sessionId);
        refreshToken.setIpAddress(ipAddress);
        refreshToken.setUserAgent(userAgent);
        refreshToken.setExpiresAt(OffsetDateTime.now().plusDays(7));
        refreshToken.setSessionExpiresAt(sessionExpiresAt);
        return refreshTokenRepository.save(refreshToken);
    }
}