package com.taskflow.backend.domain.workspace.controller;

import com.taskflow.backend.domain.workspace.dto.request.WorkspaceCreateRequest;
import com.taskflow.backend.domain.workspace.dto.request.WorkspaceInviteRequest;
import com.taskflow.backend.domain.workspace.dto.request.WorkspaceUpdateRequest;
import com.taskflow.backend.domain.workspace.dto.response.WorkspaceMemberResponse;
import com.taskflow.backend.domain.workspace.dto.response.WorkspaceResponse;
import com.taskflow.backend.domain.workspace.service.WorkspaceService;
import com.taskflow.backend.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    @PostMapping
    public ApiResponse<WorkspaceResponse> createWorkspace(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody WorkspaceCreateRequest request
    ) {
        return ApiResponse.onSuccess(
                workspaceService.createWorkspace(userId, request)
        );
    }

    @GetMapping
    public ApiResponse<List<WorkspaceResponse>> getMyWorkspaces(
            @AuthenticationPrincipal Long userId
    ) {
        return ApiResponse.onSuccess(
                workspaceService.getMyWorkspaces(userId)
        );
    }

    @GetMapping("/{workspaceId}")
    public ApiResponse<WorkspaceResponse> getWorkspace(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId
    ) {
        return ApiResponse.onSuccess(
                workspaceService.getWorkspace(userId, workspaceId)
        );
    }

    @PatchMapping("/{workspaceId}")
    public ApiResponse<WorkspaceResponse> updateWorkspace(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId,
            @Valid @RequestBody WorkspaceUpdateRequest request
    ) {
        return ApiResponse.onSuccess(
                workspaceService.updateWorkspace(userId, workspaceId, request)
        );
    }

    @DeleteMapping("/{workspaceId}")
    public ApiResponse<Void> deleteWorkspace(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId
    ) {
        workspaceService.deleteWorkspace(userId, workspaceId);
        return ApiResponse.onSuccess(null);
    }

    @PostMapping("/{workspaceId}/members")
    public ApiResponse<WorkspaceMemberResponse> inviteMember(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId,
            @Valid @RequestBody WorkspaceInviteRequest request
    ) {
        return ApiResponse.onSuccess(
                workspaceService.inviteMember(userId, workspaceId, request)
        );
    }

    @GetMapping("/{workspaceId}/members")
    public ApiResponse<List<WorkspaceMemberResponse>> getWorkspaceMembers(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId
    ) {
        return ApiResponse.onSuccess(
                workspaceService.getWorkspaceMembers(userId, workspaceId)
        );
    }
}