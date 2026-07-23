package com.taskflow.backend.domain.user.dto.response;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}