package com.jobzey.auth.service;
import com.jobzey.auth.entity.AuthUserEntity;
import com.jobzey.auth.enums.AuthActionTokenTypeEnum;

public interface AuthActionTokenService {
    String generateToken(AuthUserEntity user,AuthActionTokenTypeEnum tokenType);
    AuthUserEntity validateAndConsumeToken(String rawToken,AuthActionTokenTypeEnum tokenType);
}
