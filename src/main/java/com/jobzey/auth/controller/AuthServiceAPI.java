package com.jobzey.auth.controller;

import com.jobzey.auth.delegate.AuthServiceDelegate;
import com.jobzey.auth.delegate.EmailVerificationDelegate;
import com.jobzey.auth.dto.EmailVerificationRequestDto;
import com.jobzey.auth.dto.EmailVerificationResponseDto;
import com.jobzey.auth.dto.UserRegistrationRequestDto;
import com.jobzey.auth.dto.UserRegistrationResponseDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthServiceAPI {
    private final AuthServiceDelegate authUserDelegate;
    private final EmailVerificationDelegate emailVerificationDelegate;

    public AuthServiceAPI(AuthServiceDelegate authUserDelegate,EmailVerificationDelegate emailVerificationDelegate) {
        this.authUserDelegate = authUserDelegate;
        this.emailVerificationDelegate = emailVerificationDelegate;
    }

    @PostMapping("/register")
    public ResponseEntity<UserRegistrationResponseDto> registerUser(@Valid @RequestBody UserRegistrationRequestDto request) {
        return ResponseEntity.ok(authUserDelegate.registerUser(request));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<EmailVerificationResponseDto> verifyEmail(@Valid @RequestBody EmailVerificationRequestDto request) {
        return ResponseEntity.ok(emailVerificationDelegate.verifyEmail(request));
    }
}