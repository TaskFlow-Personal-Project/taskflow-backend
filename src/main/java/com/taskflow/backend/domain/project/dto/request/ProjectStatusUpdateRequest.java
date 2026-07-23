package com.taskflow.backend.domain.project.dto.request;

import com.taskflow.backend.domain.project.entity.ProjectStatus;
import jakarta.validation.constraints.NotNull;

public record ProjectStatusUpdateRequest(

        @NotNull(message = "프로젝트 상태는 필수입니다.")
        ProjectStatus status
) {
}