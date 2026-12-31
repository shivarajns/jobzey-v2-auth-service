package com.jobzey.auth.exceptions;
import java.net.http.HttpResponse;
import java.time.OffsetDateTime;

import com.jobzey.auth.enums.AuthErrorCodeEnum;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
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

    @ExceptionHandler(InvalidOrExpiredActionTokenException.class)
    public ResponseEntity<ApiErrorResponseDto> handleInvalidOrExpired(InvalidOrExpiredActionTokenException exception){
        ApiErrorResponseDto response = new ApiErrorResponseDto(false, exception.getErrorCode().getCode(), exception.getMessage(), OffsetDateTime.now());
        return ResponseEntity.status(400).body(response);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponseDto> handleBadCredentials(BadCredentialsException exception) {
        ApiErrorResponseDto response = new ApiErrorResponseDto(false, AuthErrorCodeEnum.INVALID_CREDENTIALS.getCode(), "Invalid email or password", OffsetDateTime.now());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiErrorResponseDto> handleDisabledAccount(DisabledException exception) {
        ApiErrorResponseDto response = new ApiErrorResponseDto(false, AuthErrorCodeEnum.ACCOUNT_NOT_ACTIVE.getCode(), "Please verify your email before logging in", OffsetDateTime.now());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }
}
