package com.jobzey.auth.enums;
import lombok.Getter;

@Getter
public enum AuthErrorCodeEnum {
    EMAIL_ALREADY_EXISTS("AUTH0001"),
    INVALID_OR_ACTION_TOKEN_EXPIRED("INVA0001"),
    INVALID_CREDENTIALS("AUTH0002"),
    ACCOUNT_NOT_ACTIVE("AUTH0003");

    private final String code;
    AuthErrorCodeEnum(String code) {
        this.code = code;
    }
}
