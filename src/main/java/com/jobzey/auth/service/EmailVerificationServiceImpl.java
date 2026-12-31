package com.jobzey.auth.service;
import com.jobzey.auth.client.EmailClient;
import com.jobzey.auth.dto.EmailRequestDto;
import com.jobzey.auth.entity.AuthUserEntity;
import com.jobzey.auth.enums.AuthActionTokenTypeEnum;
import com.jobzey.auth.enums.UserStatusEnum;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmailVerificationServiceImpl implements EmailVerificationService {
    private final AuthActionTokenService authActionTokenService;
    private final EmailClient emailClient;
    private final String verificationBaseUrl;

    public EmailVerificationServiceImpl(AuthActionTokenService authActionTokenService,EmailClient emailClient,
        @Value("${jobzey.frontend.base-url}") String verificationBaseUrl)
    {
        this.authActionTokenService = authActionTokenService;
        this.emailClient = emailClient;
        this.verificationBaseUrl = verificationBaseUrl;
    }

    @Override
    public void sendVerificationEmail(AuthUserEntity user) {
        String rawToken = authActionTokenService.generateToken(user,AuthActionTokenTypeEnum.EMAIL_VERIFICATION);
        String actionLink = verificationBaseUrl + "/verify-email?token=" + rawToken;
        EmailRequestDto emailRequestDto = new EmailRequestDto(user.getEmail(),"EMAIL_VERIFICATION",actionLink);
        emailClient.sendEmail(emailRequestDto);
    }

    @Override
    @Transactional
    public void verifyEmail(String rawToken) {
        AuthUserEntity user = authActionTokenService.validateAndConsumeToken(rawToken,AuthActionTokenTypeEnum.EMAIL_VERIFICATION);
        if (user.getStatus() != UserStatusEnum.PENDING_VERIFICATION) {
            throw new IllegalStateException("User is not pending email verification");
        }
        user.setStatus(UserStatusEnum.ACTIVE);
    }
}