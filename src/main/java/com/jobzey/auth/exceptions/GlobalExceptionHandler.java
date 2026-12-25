package com.jobzey.auth.exceptions;
import java.time.OffsetDateTime;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.jobzey.auth.dto.ApiErrorResponseDto;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponseDto> handleEmailAlreadyExists(EmailAlreadyExistsException exception) {
        ApiErrorResponseDto response = new ApiErrorResponseDto(false, exception.getErrorCode().getCode(), exception.getMessage(), OffsetDateTime.now());
        return ResponseEntity.status(409).body(response);
    }
}
