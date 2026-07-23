package com.taskflow.backend.domain.task.dto.request;

import com.taskflow.backend.domain.task.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusUpdateRequest(

        @NotNull(message = "태스크 상태는 필수입니다.")
        TaskStatus status
) {
}