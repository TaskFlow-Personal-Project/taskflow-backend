package com.taskflow.backend.domain.workspace.dto.response;

import com.taskflow.backend.domain.workspace.entity.WorkspaceMember;
import com.taskflow.backend.domain.workspace.entity.WorkspaceRole;

public record WorkspaceMemberResponse(
        Long workspaceMemberId,
        Long userId,
        String name,
        String email,
        WorkspaceRole role
) {

    public static WorkspaceMemberResponse from(WorkspaceMember workspaceMember) {
        return new WorkspaceMemberResponse(
                workspaceMember.getId(),
                workspaceMember.getUser().getId(),
                workspaceMember.getUser().getName(),
                workspaceMember.getUser().getEmail(),
                workspaceMember.getRole()
        );
    }
}