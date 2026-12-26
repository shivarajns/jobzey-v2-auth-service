package com.jobzey.auth.dto;
public record EmailRequestDto(
        String recipient,
        String emailType,
        String actionLink
) {
}