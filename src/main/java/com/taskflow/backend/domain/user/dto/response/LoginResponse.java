package com.taskflow.backend.domain.user.dto.response;

import com.taskflow.backend.domain.user.entity.Role;

public record LoginResponse(
        Long userId,
        String name,
        String email,
        Role role,
        String accessToken,
        String refreshToken
) {
}