package com.taskflow.backend.domain.workspace.dto.response;

import com.taskflow.backend.domain.workspace.entity.Workspace;

public record WorkspaceResponse(
        Long workspaceId,
        String name,
        String description,
        Long ownerId
) {

    public static WorkspaceResponse from(Workspace workspace) {
        return new WorkspaceResponse(
                workspace.getId(),
                workspace.getName(),
                workspace.getDescription(),
                workspace.getOwner().getId()
        );
    }
}