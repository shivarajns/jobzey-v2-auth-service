package com.jobzey.auth.service;
import com.jobzey.auth.entity.AuthUserEntity;
import com.jobzey.auth.entity.RefreshTokenEntity;
import java.net.InetAddress;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenService {
    String generateRefreshToken();
    String hashRefreshToken(String rawToken);
    RefreshTokenEntity saveRefreshToken(AuthUserEntity user,String rawToken,UUID sessionId,InetAddress ipAddress,String userAgent);
    Optional<RefreshTokenEntity> findByToken(String rawToken);
    void revokeSession(UUID sessionId);
    boolean isTokenValid(RefreshTokenEntity token);
    void revokeToken(RefreshTokenEntity token);
    RefreshTokenEntity rotateRefreshToken(AuthUserEntity user,String rawToken,UUID sessionId,InetAddress ipAddress,String userAgent,OffsetDateTime sessionExpiresAt);
}
