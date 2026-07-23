package com.taskflow.backend.domain.project.dto.response;

import com.taskflow.backend.domain.project.entity.Project;
import com.taskflow.backend.domain.project.entity.ProjectStatus;

public record ProjectResponse(
        Long projectId,
        Long workspaceId,
        Long creatorId,
        String name,
        String description,
        ProjectStatus status
) {

    public static ProjectResponse from(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getWorkspace().getId(),
                project.getCreator().getId(),
                project.getName(),
                project.getDescription(),
                project.getStatus()
        );
    }
}