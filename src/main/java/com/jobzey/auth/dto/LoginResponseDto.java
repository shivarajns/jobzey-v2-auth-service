package com.jobzey.auth.dto;

import java.util.UUID;
import java.util.List;

public record LoginResponseDto(
        UUID userId,
        String email,
        List<String> roles,
        String accessToken,
        String tokenType,
        long expiresIn
) {
}