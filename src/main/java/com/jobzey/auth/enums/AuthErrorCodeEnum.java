package com.jobzey.auth.enums;
import lombok.Getter;

@Getter
public enum AuthErrorCodeEnum {
    EMAIL_ALREADY_EXISTS("AUTH0001");


    private final String code;
    AuthErrorCodeEnum(String code) {
        this.code = code;
    }
}
