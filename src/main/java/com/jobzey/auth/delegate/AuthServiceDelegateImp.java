package com.jobzey.auth.delegate;
import com.jobzey.auth.dto.UserRegistrationRequestDto;
import com.jobzey.auth.dto.UserRegistrationResponseDto;
import com.jobzey.auth.entity.AuthUserEntity;
import com.jobzey.auth.service.AuthUserService;
import com.jobzey.auth.service.EmailVerificationService;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
public class AuthServiceDelegateImp implements AuthServiceDelegate {
    private final AuthUserService authUserService;
    private final EmailVerificationService emailVerificationService;

    public AuthServiceDelegateImp(AuthUserService authUserService,EmailVerificationService emailVerificationService) {
        this.authUserService = authUserService;
        this.emailVerificationService = emailVerificationService;
    }

    @Override
    public UserRegistrationResponseDto registerUser(UserRegistrationRequestDto request) {
        AuthUserEntity user = authUserService.registerUser(request.email(),request.password());
        emailVerificationService.sendVerificationEmail(user);
        return new UserRegistrationResponseDto(true,"Registration successful. Please check your email to verify your account.",OffsetDateTime.now());
    }
}
