package com.jobzey.auth.exceptions;

import com.jobzey.auth.enums.AuthErrorCodeEnum;

import lombok.Getter;

@Getter
public class EmailAlreadyExistsException extends RuntimeException {
    private final AuthErrorCodeEnum errorCode;
    public EmailAlreadyExistsException(AuthErrorCodeEnum errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
