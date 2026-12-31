package com.jobzey.auth.service;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

import com.jobzey.auth.enums.AuthErrorCodeEnum;
import com.jobzey.auth.exceptions.InvalidOrExpiredActionTokenException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.jobzey.auth.entity.AuthActionTokenEntity;
import com.jobzey.auth.entity.AuthUserEntity;
import com.jobzey.auth.enums.AuthActionTokenTypeEnum;
import com.jobzey.auth.repository.AuthActionTokenRepository;

@Service
@Transactional
public class AuthActionTokenServiceImpl implements AuthActionTokenService {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int TOKEN_EXPIRY_MINUTES = 30;
    private final AuthActionTokenRepository authActionTokenRepository;

    public AuthActionTokenServiceImpl(AuthActionTokenRepository authActionTokenRepository) {
        this.authActionTokenRepository = authActionTokenRepository;
    }

    @Override
    public String generateToken(AuthUserEntity user,AuthActionTokenTypeEnum tokenType) {
        // Revoke previous active tokens of the same type
        List<AuthActionTokenEntity> existingTokens = authActionTokenRepository.findAllByUser_IdAndTokenType(user.getId(), tokenType);
        OffsetDateTime now = OffsetDateTime.now();
        existingTokens.stream().filter(token -> token.getConsumedAt() == null && token.getRevokedAt() == null).forEach(token -> token.setRevokedAt(now));
        // Generate a secure random token
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        // Store only the SHA-256 hash
        AuthActionTokenEntity tokenEntity = new AuthActionTokenEntity();
        tokenEntity.setUser(user);
        tokenEntity.setTokenHash(hashToken(rawToken));
        tokenEntity.setTokenType(tokenType);
        tokenEntity.setExpiresAt(now.plusMinutes(TOKEN_EXPIRY_MINUTES));
        authActionTokenRepository.save(tokenEntity);
        return rawToken;
    }

    @Override
    public AuthUserEntity validateAndConsumeToken(String rawToken, AuthActionTokenTypeEnum tokenType) {
        String tokenHash = hashToken(rawToken);
        AuthActionTokenEntity tokenEntity = authActionTokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() -> new InvalidOrExpiredActionTokenException("Invalid or Expired Action Token", AuthErrorCodeEnum.INVALID_OR_ACTION_TOKEN_EXPIRED));
        OffsetDateTime now = OffsetDateTime.now();
        if (tokenEntity.getTokenType() != tokenType || tokenEntity.getConsumedAt() != null || tokenEntity.getRevokedAt() != null || !tokenEntity.getExpiresAt().isAfter(now)) {
            throw new InvalidOrExpiredActionTokenException("Invalid or Expired Action Token", AuthErrorCodeEnum.INVALID_OR_ACTION_TOKEN_EXPIRED);
        }
        // Mark token as consumed
        tokenEntity.setConsumedAt(now);
        return tokenEntity.getUser();
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 algorithm not available", exception);
        }
    }
}

