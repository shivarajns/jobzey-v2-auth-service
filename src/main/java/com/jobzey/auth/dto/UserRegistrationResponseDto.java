package com.jobzey.auth.dto;
import java.time.OffsetDateTime;

public record UserRegistrationResponseDto(
        boolean success,
        String message,
        OffsetDateTime timestamp
) {}