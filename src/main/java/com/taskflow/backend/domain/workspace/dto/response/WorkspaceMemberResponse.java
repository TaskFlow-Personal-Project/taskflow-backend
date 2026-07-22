package com.taskflow.backend.domain.workspace.dto.response;

import com.taskflow.backend.domain.workspace.entity.WorkspaceMember;
import com.taskflow.backend.domain.workspace.entity.WorkspaceRole;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class WorkspaceMemberResponse {

    private Long workspaceMemberId;
    private Long userId;
    private String name;
    private String email;
    private WorkspaceRole role;

    public static WorkspaceMemberResponse from(WorkspaceMember workspaceMember) {
        return WorkspaceMemberResponse.builder()
                .workspaceMemberId(workspaceMember.getId())
                .userId(workspaceMember.getUser().getId())
                .name(workspaceMember.getUser().getName())
                .email(workspaceMember.getUser().getEmail())
                .role(workspaceMember.getRole())
                .build();
    }
}