package com.jobzey.auth.delegate;

import com.jobzey.auth.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthServiceDelegate {
    UserRegistrationResponseDto registerUser(UserRegistrationRequestDto request);
    LoginResponseDto login(LoginRequestDto request, HttpServletRequest httpRequest, HttpServletResponse httpResponse);
    LoginResponseDto refreshTokens(HttpServletResponse httpResponse,HttpServletRequest httpRequest);
}
