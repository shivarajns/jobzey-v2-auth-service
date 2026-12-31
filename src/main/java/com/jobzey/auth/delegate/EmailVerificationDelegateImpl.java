package com.jobzey.auth.delegate;
import com.jobzey.auth.dto.EmailVerificationRequestDto;
import com.jobzey.auth.dto.EmailVerificationResponseDto;
import com.jobzey.auth.service.EmailVerificationService;
import org.springframework.stereotype.Component;
import java.time.OffsetDateTime;

@Component
public class EmailVerificationDelegateImpl implements EmailVerificationDelegate {
    private final EmailVerificationService emailVerificationService;
    public EmailVerificationDelegateImpl(EmailVerificationService emailVerificationService) {
        this.emailVerificationService = emailVerificationService;
    }

    @Override
    public EmailVerificationResponseDto verifyEmail(EmailVerificationRequestDto request) {
        emailVerificationService.verifyEmail(request.token());
        return new EmailVerificationResponseDto(true,"Email verified successfully. Your account is now active.",OffsetDateTime.now());
    }
}