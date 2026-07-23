package com.taskflow.backend.domain.workspace.controller;

import com.taskflow.backend.domain.workspace.dto.request.WorkspaceCreateRequest;
import com.taskflow.backend.domain.workspace.dto.request.WorkspaceInviteRequest;
import com.taskflow.backend.domain.workspace.dto.request.WorkspaceUpdateRequest;
import com.taskflow.backend.domain.workspace.dto.response.WorkspaceMemberResponse;
import com.taskflow.backend.domain.workspace.dto.response.WorkspaceResponse;
import com.taskflow.backend.domain.workspace.service.WorkspaceService;
import com.taskflow.backend.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Workspace API", description = "워크스페이스 생성, 조회, 수정, 삭제, 멤버 관리 API")
@RestController
@RequestMapping("/api/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    @Operation(summary = "워크스페이스 생성", description = "로그인한 사용자가 워크스페이스를 생성합니다. 생성자는 자동으로 OWNER 멤버가 됩니다.")
    @PostMapping
    public ApiResponse<WorkspaceResponse> createWorkspace(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody WorkspaceCreateRequest request
    ) {
        return ApiResponse.onSuccess(
                workspaceService.createWorkspace(userId, request)
        );
    }

    @Operation(summary = "내 워크스페이스 목록 조회", description = "현재 로그인한 사용자가 참여 중인 워크스페이스 목록을 조회합니다.")
    @GetMapping
    public ApiResponse<List<WorkspaceResponse>> getMyWorkspaces(
            @AuthenticationPrincipal Long userId
    ) {
        return ApiResponse.onSuccess(
                workspaceService.getMyWorkspaces(userId)
        );
    }

    @Operation(summary = "워크스페이스 단건 조회", description = "워크스페이스 ID를 기준으로 워크스페이스 정보를 조회합니다. 해당 워크스페이스 멤버만 조회할 수 있습니다.")
    @GetMapping("/{workspaceId}")
    public ApiResponse<WorkspaceResponse> getWorkspace(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId
    ) {
        return ApiResponse.onSuccess(
                workspaceService.getWorkspace(userId, workspaceId)
        );
    }

    @Operation(summary = "워크스페이스 수정", description = "워크스페이스 이름과 설명을 수정합니다. OWNER 권한 사용자만 수정할 수 있습니다.")
    @PatchMapping("/{workspaceId}")
    public ApiResponse<WorkspaceResponse> updateWorkspace(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Valid @RequestBody WorkspaceUpdateRequest request
    ) {
        return ApiResponse.onSuccess(
                workspaceService.updateWorkspace(userId, workspaceId, request)
        );
    }

    @Operation(summary = "워크스페이스 삭제", description = "워크스페이스를 삭제합니다. OWNER 권한 사용자만 삭제할 수 있습니다.")
    @DeleteMapping("/{workspaceId}")
    public ApiResponse<Void> deleteWorkspace(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId
    ) {
        workspaceService.deleteWorkspace(userId, workspaceId);
        return ApiResponse.onSuccess(null);
    }

    @Operation(summary = "워크스페이스 멤버 초대", description = "이메일을 기준으로 사용자를 워크스페이스 멤버로 추가합니다. OWNER 권한 사용자만 초대할 수 있습니다.")
    @PostMapping("/{workspaceId}/members")
    public ApiResponse<WorkspaceMemberResponse> inviteMember(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Valid @RequestBody WorkspaceInviteRequest request
    ) {
        return ApiResponse.onSuccess(
                workspaceService.inviteMember(userId, workspaceId, request)
        );
    }

    @Operation(summary = "워크스페이스 멤버 목록 조회", description = "워크스페이스에 참여 중인 멤버 목록을 조회합니다. 해당 워크스페이스 멤버만 조회할 수 있습니다.")
    @GetMapping("/{workspaceId}/members")
    public ApiResponse<List<WorkspaceMemberResponse>> getWorkspaceMembers(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId
    ) {
        return ApiResponse.onSuccess(
                workspaceService.getWorkspaceMembers(userId, workspaceId)
        );
    }
}