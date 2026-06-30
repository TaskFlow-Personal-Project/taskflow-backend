package com.taskflow.backend.domain.user.dto.response;

import com.taskflow.backend.domain.user.entity.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponse {

    private Long userId;
    private String name;
    private String email;
    private Role role;
    private String accessToken;
    private String refreshToken;
}