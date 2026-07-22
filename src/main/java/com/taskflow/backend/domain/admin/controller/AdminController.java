package com.taskflow.backend.domain.admin.controller;

import com.taskflow.backend.global.response.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminController {

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/admin/test")
    public ApiResponse<String> adminTest() {
        return ApiResponse.onSuccess("ADMIN 권한 접근 성공");
    }
}