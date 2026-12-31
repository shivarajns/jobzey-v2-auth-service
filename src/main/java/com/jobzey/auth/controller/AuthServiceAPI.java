package com.jobzey.auth.controller;

import com.jobzey.auth.delegate.AuthServiceDelegate;
import com.jobzey.auth.delegate.EmailVerificationDelegate;
import com.jobzey.auth.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;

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
    public ResponseEntity<ApiSuccessResponseDto<UserRegistrationResponseDto>> registerUser(@Valid @RequestBody UserRegistrationRequestDto request) {
        return ResponseEntity.ok( new ApiSuccessResponseDto<>(true, "User Registration Success", authUserDelegate.registerUser(request), OffsetDateTime.now(), HttpStatus.OK.value()));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiSuccessResponseDto<EmailVerificationResponseDto>> verifyEmail(@Valid @RequestBody EmailVerificationRequestDto request) {
        return ResponseEntity.ok(new ApiSuccessResponseDto<>(true, "Email Verification Success", emailVerificationDelegate.verifyEmail(request), OffsetDateTime.now(), HttpStatus.OK.value()));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiSuccessResponseDto<LoginResponseDto>> login(@Valid @RequestBody LoginRequestDto request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        return ResponseEntity.ok(new ApiSuccessResponseDto<>(true, "User Login Success", authUserDelegate.login(request, httpRequest, httpResponse), OffsetDateTime.now(), HttpStatus.OK.value()));
    }

    @GetMapping("/test")
    public ResponseEntity<String> testAuthentication() {
        return ResponseEntity.ok("JWT authentication successful");
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiSuccessResponseDto<LoginResponseDto>> refreshTokens(HttpServletResponse httpResponse,HttpServletRequest httpRequest) {
        return ResponseEntity.ok(new ApiSuccessResponseDto<>(true,"Token refreshed successfully",authUserDelegate.refreshTokens(httpResponse, httpRequest),OffsetDateTime.now(),HttpStatus.OK.value()));
    }

    @GetMapping("/csrf")
    public ResponseEntity<String> getCsrfToken(CsrfToken csrfToken) {
        return ResponseEntity.ok(csrfToken.getToken());
    }
}