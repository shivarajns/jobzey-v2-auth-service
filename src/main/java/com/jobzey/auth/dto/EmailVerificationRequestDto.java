package com.jobzey.auth.dto;
import jakarta.validation.constraints.NotBlank;

public record EmailVerificationRequestDto(
        @NotBlank(message = "Verification token is required")
        String token
) {
}