package com.taskflow.backend.domain.project.controller;

import com.taskflow.backend.domain.project.dto.request.ProjectCreateRequest;
import com.taskflow.backend.domain.project.dto.request.ProjectStatusUpdateRequest;
import com.taskflow.backend.domain.project.dto.request.ProjectUpdateRequest;
import com.taskflow.backend.domain.project.dto.response.ProjectResponse;
import com.taskflow.backend.domain.project.service.ProjectService;
import com.taskflow.backend.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Project API", description = "프로젝트 생성, 조회, 수정, 삭제, 상태 변경 API")
@RestController
@RequestMapping("/api/workspaces/{workspaceId}/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @Operation(summary = "프로젝트 생성", description = "워크스페이스 안에 프로젝트를 생성합니다. 워크스페이스 멤버만 생성할 수 있습니다.")
    @PostMapping
    public ApiResponse<ProjectResponse> createProject(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Valid @RequestBody ProjectCreateRequest request
    ) {
        return ApiResponse.onSuccess(
                projectService.createProject(userId, workspaceId, request)
        );
    }

    @Operation(summary = "프로젝트 목록 조회", description = "워크스페이스에 속한 프로젝트 목록을 조회합니다. 워크스페이스 멤버만 조회할 수 있습니다.")
    @GetMapping
    public ApiResponse<List<ProjectResponse>> getProjects(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId
    ) {
        return ApiResponse.onSuccess(
                projectService.getProjects(userId, workspaceId)
        );
    }

    @Operation(summary = "프로젝트 단건 조회", description = "프로젝트 ID를 기준으로 프로젝트 정보를 조회합니다. 해당 워크스페이스에 속한 프로젝트만 조회할 수 있습니다.")
    @GetMapping("/{projectId}")
    public ApiResponse<ProjectResponse> getProject(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId
    ) {
        return ApiResponse.onSuccess(
                projectService.getProject(userId, workspaceId, projectId)
        );
    }

    @Operation(summary = "프로젝트 수정", description = "프로젝트 이름과 설명을 수정합니다. 워크스페이스 멤버만 수정할 수 있습니다.")
    @PatchMapping("/{projectId}")
    public ApiResponse<ProjectResponse> updateProject(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectUpdateRequest request
    ) {
        return ApiResponse.onSuccess(
                projectService.updateProject(
                        userId,
                        workspaceId,
                        projectId,
                        request
                )
        );
    }

    @Operation(summary = "프로젝트 상태 변경", description = "프로젝트 상태를 ACTIVE 또는 ARCHIVED로 변경합니다.")
    @PatchMapping("/{projectId}/status")
    public ApiResponse<ProjectResponse> updateProjectStatus(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectStatusUpdateRequest request
    ) {
        return ApiResponse.onSuccess(
                projectService.updateProjectStatus(
                        userId,
                        workspaceId,
                        projectId,
                        request
                )
        );
    }

    @Operation(summary = "프로젝트 삭제", description = "프로젝트를 삭제합니다. 워크스페이스 멤버만 삭제할 수 있습니다.")
    @DeleteMapping("/{projectId}")
    public ApiResponse<Void> deleteProject(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId
    ) {
        projectService.deleteProject(
                userId,
                workspaceId,
                projectId
        );

        return ApiResponse.onSuccess(null);
    }
}