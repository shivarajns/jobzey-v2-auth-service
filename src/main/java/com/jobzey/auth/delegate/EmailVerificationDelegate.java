package com.jobzey.auth.delegate;
import com.jobzey.auth.dto.EmailVerificationRequestDto;
import com.jobzey.auth.dto.EmailVerificationResponseDto;

public interface EmailVerificationDelegate {
    EmailVerificationResponseDto verifyEmail(EmailVerificationRequestDto request);
}