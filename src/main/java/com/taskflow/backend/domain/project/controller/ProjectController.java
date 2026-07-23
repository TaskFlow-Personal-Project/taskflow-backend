package com.taskflow.backend.domain.project.controller;

import com.taskflow.backend.domain.project.dto.request.ProjectCreateRequest;
import com.taskflow.backend.domain.project.dto.response.ProjectResponse;
import com.taskflow.backend.domain.project.service.ProjectService;
import com.taskflow.backend.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    public ApiResponse<ProjectResponse> createProject(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId,
            @Valid @RequestBody ProjectCreateRequest request
    ) {
        return ApiResponse.onSuccess(
                projectService.createProject(userId, workspaceId, request)
        );
    }

    @GetMapping
    public ApiResponse<List<ProjectResponse>> getProjects(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId
    ) {
        return ApiResponse.onSuccess(
                projectService.getProjects(userId, workspaceId)
        );
    }

    @GetMapping("/{projectId}")
    public ApiResponse<ProjectResponse> getProject(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId,
            @PathVariable Long projectId
    ) {
        return ApiResponse.onSuccess(
                projectService.getProject(userId, workspaceId, projectId)
        );
    }
}