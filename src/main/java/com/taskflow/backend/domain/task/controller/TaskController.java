package com.taskflow.backend.domain.task.controller;

import com.taskflow.backend.domain.task.dto.request.TaskAssigneeUpdateRequest;
import com.taskflow.backend.domain.task.dto.request.TaskCreateRequest;
import com.taskflow.backend.domain.task.dto.request.TaskSearchCondition;
import com.taskflow.backend.domain.task.dto.request.TaskStatusUpdateRequest;
import com.taskflow.backend.domain.task.dto.request.TaskUpdateRequest;
import com.taskflow.backend.domain.task.dto.response.TaskResponse;
import com.taskflow.backend.domain.task.entity.TaskStatus;
import com.taskflow.backend.domain.task.service.TaskService;
import com.taskflow.backend.global.response.ApiResponse;
import com.taskflow.backend.global.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/projects/{projectId}/tasks")
@RequiredArgsConstructor
@Tag(name = "Task API", description = "태스크 생성, 조회, 검색, 수정, 삭제, 상태 변경, 담당자 변경 API")
public class TaskController {

    private final TaskService taskService;

    @Operation(summary = "태스크 생성", description = "프로젝트 안에 태스크를 생성합니다. 워크스페이스 멤버만 생성할 수 있으며, 담당자는 워크스페이스 멤버만 지정할 수 있습니다.")
    @PostMapping
    public ApiResponse<TaskResponse> createTask(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Valid @RequestBody TaskCreateRequest request
    ) {
        return ApiResponse.onSuccess(
                taskService.createTask(
                        userId,
                        workspaceId,
                        projectId,
                        request
                )
        );
    }

    @Operation(summary = "태스크 목록 검색/필터링 조회", description = "프로젝트에 속한 태스크 목록을 페이지네이션으로 조회합니다. 상태, 담당자, 제목 키워드로 필터링할 수 있습니다.")
    @GetMapping
    public ApiResponse<PageResponse<TaskResponse>> getTasks(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Parameter(description = "태스크 상태 필터", example = "TODO")
            @RequestParam(required = false) TaskStatus status,
            @Parameter(description = "담당자 ID 필터", example = "2")
            @RequestParam(required = false) Long assigneeId,
            @Parameter(description = "제목 키워드 검색", example = "회원가입")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "페이지 번호", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "페이지 크기", example = "10")
            @RequestParam(defaultValue = "10") int size
    ) {
        TaskSearchCondition condition = new TaskSearchCondition(
                status,
                assigneeId,
                keyword
        );

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "dueDate")
                        .and(Sort.by(Sort.Direction.DESC, "createdAt"))
        );

        return ApiResponse.onSuccess(
                taskService.getTasks(
                        userId,
                        workspaceId,
                        projectId,
                        condition,
                        pageable
                )
        );
    }

    @Operation(summary = "태스크 단건 조회", description = "태스크 ID를 기준으로 태스크 상세 정보를 조회합니다.")
    @GetMapping("/{taskId}")
    public ApiResponse<TaskResponse> getTask(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Parameter(description = "태스크 ID", example = "1")
            @PathVariable Long taskId
    ) {
        return ApiResponse.onSuccess(
                taskService.getTask(
                        userId,
                        workspaceId,
                        projectId,
                        taskId
                )
        );
    }

    @Operation(summary = "태스크 수정", description = "태스크 제목, 설명, 마감일을 수정합니다.")
    @PatchMapping("/{taskId}")
    public ApiResponse<TaskResponse> updateTask(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Parameter(description = "태스크 ID", example = "1")
            @PathVariable Long taskId,
            @Valid @RequestBody TaskUpdateRequest request
    ) {
        return ApiResponse.onSuccess(
                taskService.updateTask(
                        userId,
                        workspaceId,
                        projectId,
                        taskId,
                        request
                )
        );
    }

    @Operation(summary = "태스크 상태 변경", description = "태스크 상태를 TODO, IN_PROGRESS, DONE 중 하나로 변경합니다.")
    @PatchMapping("/{taskId}/status")
    public ApiResponse<TaskResponse> updateTaskStatus(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Parameter(description = "태스크 ID", example = "1")
            @PathVariable Long taskId,
            @Valid @RequestBody TaskStatusUpdateRequest request
    ) {
        return ApiResponse.onSuccess(
                taskService.updateTaskStatus(
                        userId,
                        workspaceId,
                        projectId,
                        taskId,
                        request
                )
        );
    }

    @Operation(summary = "태스크 담당자 변경", description = "태스크 담당자를 지정하거나 해제합니다. 담당자는 워크스페이스 멤버여야 합니다.")
    @PatchMapping("/{taskId}/assignee")
    public ApiResponse<TaskResponse> updateTaskAssignee(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Parameter(description = "태스크 ID", example = "1")
            @PathVariable Long taskId,
            @RequestBody TaskAssigneeUpdateRequest request
    ) {
        return ApiResponse.onSuccess(
                taskService.updateTaskAssignee(
                        userId,
                        workspaceId,
                        projectId,
                        taskId,
                        request
                )
        );
    }

    @Operation(summary = "태스크 삭제", description = "태스크를 삭제합니다.")
    @DeleteMapping("/{taskId}")
    public ApiResponse<Void> deleteTask(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Parameter(description = "태스크 ID", example = "1")
            @PathVariable Long taskId
    ) {
        taskService.deleteTask(
                userId,
                workspaceId,
                projectId,
                taskId
        );

        return ApiResponse.onSuccess(null);
    }
}