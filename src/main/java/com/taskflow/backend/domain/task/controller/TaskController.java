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
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ApiResponse<TaskResponse> createTask(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId,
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

    @GetMapping
    public ApiResponse<PageResponse<TaskResponse>> getTasks(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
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

    @GetMapping("/{taskId}")
    public ApiResponse<TaskResponse> getTask(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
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

    @PatchMapping("/{taskId}")
    public ApiResponse<TaskResponse> updateTask(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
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

    @PatchMapping("/{taskId}/status")
    public ApiResponse<TaskResponse> updateTaskStatus(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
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

    @PatchMapping("/{taskId}/assignee")
    public ApiResponse<TaskResponse> updateTaskAssignee(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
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

    @DeleteMapping("/{taskId}")
    public ApiResponse<Void> deleteTask(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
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