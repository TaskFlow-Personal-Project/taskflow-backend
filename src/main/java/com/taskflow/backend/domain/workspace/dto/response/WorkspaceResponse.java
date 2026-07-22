package com.taskflow.backend.domain.workspace.dto.response;

import com.taskflow.backend.domain.workspace.entity.Workspace;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class WorkspaceResponse {

    private Long workspaceId;
    private String name;
    private String description;
    private Long ownerId;

    public static WorkspaceResponse from(Workspace workspace) {
        return WorkspaceResponse.builder()
                .workspaceId(workspace.getId())
                .name(workspace.getName())
                .description(workspace.getDescription())
                .ownerId(workspace.getOwner().getId())
                .build();
    }
}