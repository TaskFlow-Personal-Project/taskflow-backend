package com.taskflow.backend.domain.workspace.repository;

import com.taskflow.backend.domain.workspace.entity.WorkspaceMember;
import com.taskflow.backend.domain.workspace.entity.WorkspaceRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMember, Long> {

    boolean existsByWorkspaceIdAndUserId(Long workspaceId, Long userId);

    boolean existsByWorkspaceIdAndUserIdAndRole(
            Long workspaceId,
            Long userId,
            WorkspaceRole role
    );

    List<WorkspaceMember> findAllByUserId(Long userId);

    List<WorkspaceMember> findAllByWorkspaceId(Long workspaceId);

    void deleteAllByWorkspaceId(Long workspaceId);
}