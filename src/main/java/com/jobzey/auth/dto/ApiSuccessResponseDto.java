package com.jobzey.auth.dto;
import java.time.OffsetDateTime;

public record ApiSuccessResponseDto<T>(
        boolean success,
        String message,
        T data,
        OffsetDateTime time,
        int statusCode
) {
}
