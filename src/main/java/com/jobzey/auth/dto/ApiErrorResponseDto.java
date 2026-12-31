package com.jobzey.auth.dto;
import java.time.OffsetDateTime;

public record ApiErrorResponseDto(
        boolean success,
        String code,
        String message,
        OffsetDateTime time
) {
}
