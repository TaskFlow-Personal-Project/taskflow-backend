package com.taskflow.backend.domain.user.dto.response;

import com.taskflow.backend.domain.user.entity.Role;
import com.taskflow.backend.domain.user.entity.User;

public record SignupResponse(
        Long userId,
        String name,
        String email,
        Role role
) {

    public static SignupResponse from(User user) {
        return new SignupResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}