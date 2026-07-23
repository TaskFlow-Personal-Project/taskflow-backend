package com.taskflow.backend.domain.user.controller;

import com.taskflow.backend.domain.user.dto.request.LoginRequest;
import com.taskflow.backend.domain.user.dto.request.LogoutRequest;
import com.taskflow.backend.domain.user.dto.request.SignupRequest;
import com.taskflow.backend.domain.user.dto.request.TokenReissueRequest;
import com.taskflow.backend.domain.user.dto.response.LoginResponse;
import com.taskflow.backend.domain.user.dto.response.SignupResponse;
import com.taskflow.backend.domain.user.dto.response.TokenResponse;
import com.taskflow.backend.domain.user.service.AuthService;
import com.taskflow.backend.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Auth API", description = "회원가입, 로그인, 토큰 재발급, 로그아웃 API")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "회원가입", description = "이름, 이메일, 비밀번호를 입력받아 사용자를 생성합니다.")
    @PostMapping("/signup")
    public ApiResponse<SignupResponse> signup(
            @Valid @RequestBody SignupRequest request
    ) {
        return ApiResponse.onSuccess(authService.signup(request));
    }

    @Operation(summary = "로그인", description = "이메일과 비밀번호를 검증하고 Access Token과 Refresh Token을 발급합니다.")
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        return ApiResponse.onSuccess(authService.login(request));
    }

    @Operation(summary = "토큰 재발급", description = "Refresh Token을 검증하고 새로운 Access Token과 Refresh Token을 발급합니다.")
    @PostMapping("/reissue")
    public ApiResponse<TokenResponse> reissue(
            @Valid @RequestBody TokenReissueRequest request
    ) {
        return ApiResponse.onSuccess(authService.reissue(request));
    }

    @Operation(summary = "로그아웃", description = "Refresh Token을 검증한 뒤 Redis에 저장된 Refresh Token을 삭제합니다.")
    @PostMapping("/logout")
    public ApiResponse<Void> logout(
            @Valid @RequestBody LogoutRequest request
    ) {
        authService.logout(request);
        return ApiResponse.onSuccess(null);
    }
}