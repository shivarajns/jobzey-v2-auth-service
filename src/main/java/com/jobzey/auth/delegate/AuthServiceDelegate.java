package com.jobzey.auth.delegate;

import com.jobzey.auth.dto.UserRegistrationRequestDto;
import com.jobzey.auth.dto.UserRegistrationResponseDto;

public interface AuthServiceDelegate {
    UserRegistrationResponseDto registerUser(UserRegistrationRequestDto request);
}
