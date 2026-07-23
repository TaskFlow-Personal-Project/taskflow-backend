package com.taskflow.backend.domain.task.dto.request;

import com.taskflow.backend.domain.task.entity.TaskStatus;

public record TaskSearchCondition(
        TaskStatus status,
        Long assigneeId,
        String keyword
) {
}