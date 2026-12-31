package com.jobzey.auth.service;
import com.jobzey.auth.entity.AuthUserEntity;

public interface EmailVerificationService {
    void sendVerificationEmail(AuthUserEntity user);
    void verifyEmail(String rawToken);
}