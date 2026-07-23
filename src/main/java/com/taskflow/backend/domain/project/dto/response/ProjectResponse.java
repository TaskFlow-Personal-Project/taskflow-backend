package com.taskflow.backend.domain.project.dto.response;

import com.taskflow.backend.domain.project.entity.Project;
import com.taskflow.backend.domain.project.entity.ProjectStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProjectResponse {

    private Long projectId;
    private Long workspaceId;
    private Long creatorId;
    private String name;
    private String description;
    private ProjectStatus status;

    public static ProjectResponse from(Project project) {
        return ProjectResponse.builder()
                .projectId(project.getId())
                .workspaceId(project.getWorkspace().getId())
                .creatorId(project.getCreator().getId())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus())
                .build();
    }
}