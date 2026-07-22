package com.taskflow.backend.domain.workspace.controller;

import com.taskflow.backend.domain.workspace.dto.request.WorkspaceCreateRequest;
import com.taskflow.backend.domain.workspace.dto.response.WorkspaceResponse;
import com.taskflow.backend.domain.workspace.service.WorkspaceService;
import com.taskflow.backend.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    @PostMapping("/api/workspaces")
    public ApiResponse<WorkspaceResponse> createWorkspace(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody WorkspaceCreateRequest request
    ) {
        return ApiResponse.onSuccess(
                workspaceService.createWorkspace(userId, request)
        );
    }
}