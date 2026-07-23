package com.taskflow.backend.domain.task.controller;

import com.taskflow.backend.domain.task.dto.request.TaskCreateRequest;
import com.taskflow.backend.domain.task.dto.response.TaskResponse;
import com.taskflow.backend.domain.task.service.TaskService;
import com.taskflow.backend.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public ApiResponse<List<TaskResponse>> getTasks(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long workspaceId,
            @PathVariable Long projectId
    ) {
        return ApiResponse.onSuccess(
                taskService.getTasks(
                        userId,
                        workspaceId,
                        projectId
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
}