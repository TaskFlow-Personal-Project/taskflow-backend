package com.taskflow.backend.domain.task.dto.response;

import com.taskflow.backend.domain.task.entity.Task;
import com.taskflow.backend.domain.task.entity.TaskStatus;

import java.time.LocalDate;

public record TaskResponse(
        Long taskId,
        Long projectId,
        Long creatorId,
        Long assigneeId,
        String title,
        String description,
        TaskStatus status,
        LocalDate dueDate,
        Long version
) {

    public static TaskResponse from(Task task) {
        Long assigneeId = task.getAssignee() == null
                ? null
                : task.getAssignee().getId();

        return new TaskResponse(
                task.getId(),
                task.getProject().getId(),
                task.getCreator().getId(),
                assigneeId,
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getDueDate(),
                task.getVersion()
        );
    }
}