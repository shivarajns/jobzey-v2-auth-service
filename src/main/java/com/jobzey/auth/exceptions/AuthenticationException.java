package com.jobzey.auth.exceptions;
import com.jobzey.auth.enums.AuthErrorCodeEnum;
import lombok.Getter;

@Getter
public class AuthenticationException extends RuntimeException {
    private final AuthErrorCodeEnum errorCode;
    public AuthenticationException(AuthErrorCodeEnum errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}