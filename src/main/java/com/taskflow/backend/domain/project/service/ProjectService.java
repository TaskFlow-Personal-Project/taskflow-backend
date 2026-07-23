package com.taskflow.backend.domain.project.service;

import com.taskflow.backend.domain.project.dto.request.ProjectCreateRequest;
import com.taskflow.backend.domain.project.dto.response.ProjectResponse;
import com.taskflow.backend.domain.project.entity.Project;
import com.taskflow.backend.domain.project.entity.ProjectStatus;
import com.taskflow.backend.domain.project.repository.ProjectRepository;
import com.taskflow.backend.domain.user.entity.User;
import com.taskflow.backend.domain.user.repository.UserRepository;
import com.taskflow.backend.domain.workspace.entity.Workspace;
import com.taskflow.backend.domain.workspace.repository.WorkspaceMemberRepository;
import com.taskflow.backend.domain.workspace.repository.WorkspaceRepository;
import com.taskflow.backend.global.exception.BusinessException;
import com.taskflow.backend.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final UserRepository userRepository;

    @Transactional
    public ProjectResponse createProject(
            Long userId,
            Long workspaceId,
            ProjectCreateRequest request
    ) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new BusinessException(ErrorCode.WORKSPACE_NOT_FOUND));

        validateWorkspaceMember(userId, workspaceId);

        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Project project = Project.builder()
                .workspace(workspace)
                .creator(creator)
                .name(request.name())
                .description(request.description())
                .status(ProjectStatus.ACTIVE)
                .build();

        Project savedProject = projectRepository.save(project);

        return ProjectResponse.from(savedProject);
    }

    private void validateWorkspaceMember(
            Long userId,
            Long workspaceId
    ) {
        boolean isMember = workspaceMemberRepository.existsByWorkspaceIdAndUserId(
                workspaceId,
                userId
        );

        if (!isMember) {
            throw new BusinessException(ErrorCode.WORKSPACE_ACCESS_DENIED);
        }
    }
}