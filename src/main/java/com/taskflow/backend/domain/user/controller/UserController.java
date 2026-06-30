package com.taskflow.backend.domain.user.controller;

import com.taskflow.backend.domain.user.dto.response.UserMeResponse;
import com.taskflow.backend.domain.user.service.UserService;
import com.taskflow.backend.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ApiResponse<UserMeResponse> getMyInfo(
            @AuthenticationPrincipal Long userId
    ) {
        return ApiResponse.onSuccess(userService.getMyInfo(userId));
    }
}