package com.jobzey.auth.exceptions;

import com.jobzey.auth.enums.AuthErrorCodeEnum;
import lombok.Getter;

@Getter
public class InvalidOrExpiredActionTokenException extends RuntimeException {
    private final AuthErrorCodeEnum errorCode;
    public InvalidOrExpiredActionTokenException(String message, AuthErrorCodeEnum errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}
