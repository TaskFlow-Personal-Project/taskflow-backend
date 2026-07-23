package com.taskflow.backend.domain.user.dto.response;

import com.taskflow.backend.domain.user.entity.Role;
import com.taskflow.backend.domain.user.entity.User;

public record UserMeResponse(
        Long userId,
        String name,
        String email,
        Role role
) {

    public static UserMeResponse from(User user) {
        return new UserMeResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}