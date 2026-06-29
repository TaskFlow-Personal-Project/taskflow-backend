package com.taskflow.backend.domain.user.dto.response;

import com.taskflow.backend.domain.user.entity.Role;
import com.taskflow.backend.domain.user.entity.User;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SignupResponse {

    private Long userId;
    private String name;
    private String email;
    private Role role;

    public static SignupResponse from(User user) {
        return SignupResponse.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}