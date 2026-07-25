package com.taskflow.backend.domain.user.controller;

import com.taskflow.backend.domain.user.dto.request.PasswordUpdateRequest;
import com.taskflow.backend.domain.user.dto.request.UserUpdateRequest;
import com.taskflow.backend.domain.user.dto.response.UserMeResponse;
import com.taskflow.backend.domain.user.service.UserService;
import com.taskflow.backend.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "User API", description = "현재 로그인 사용자 정보 API")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "내 정보 조회", description = "Access Token을 기반으로 현재 로그인한 사용자의 정보를 조회합니다.")
    @GetMapping("/me")
    public ApiResponse<UserMeResponse> getMyInfo(
            @AuthenticationPrincipal Long userId
    ) {
        return ApiResponse.onSuccess(userService.getMyInfo(userId));
    }

    @Operation(summary = "내 정보 수정", description = "현재 비밀번호 확인 후 이름과 이메일을 수정합니다.")
    @PatchMapping("/me")
    public ApiResponse<UserMeResponse> updateMyInfo(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody UserUpdateRequest request
    ) {
        return ApiResponse.onSuccess(userService.updateMyInfo(userId, request));
    }

    @Operation(summary = "비밀번호 변경", description = "현재 비밀번호 확인 후 새 비밀번호로 변경합니다.")
    @PatchMapping("/me/password")
    public ApiResponse<Void> updatePassword(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody PasswordUpdateRequest request
    ) {
        userService.updatePassword(userId, request);
        return ApiResponse.onSuccess(null);
    }
}