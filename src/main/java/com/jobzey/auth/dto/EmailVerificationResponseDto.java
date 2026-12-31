package com.jobzey.auth.dto;
import java.time.OffsetDateTime;

public record EmailVerificationResponseDto(
        boolean success,
        String message,
        OffsetDateTime timestamp
) {
}