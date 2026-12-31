package com.jobzey.auth.service;
import com.jobzey.auth.entity.AuthUserEntity;

public interface JwtService {
    String generateAccessToken(AuthUserEntity user);
    String extractUserId(String token);
    boolean isTokenValid(String token);
}