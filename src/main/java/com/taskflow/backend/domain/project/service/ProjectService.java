package com.taskflow.backend.domain.project.service;

import com.taskflow.backend.domain.project.dto.request.ProjectCreateRequest;
import com.taskflow.backend.domain.project.dto.request.ProjectStatusUpdateRequest;
import com.taskflow.backend.domain.project.dto.request.ProjectUpdateRequest;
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

import java.util.List;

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

    public List<ProjectResponse> getProjects(
            Long userId,
            Long workspaceId
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        return projectRepository.findAllByWorkspaceId(workspaceId)
                .stream()
                .map(ProjectResponse::from)
                .toList();
    }

    public ProjectResponse getProject(
            Long userId,
            Long workspaceId,
            Long projectId
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        Project project = getProjectInWorkspace(
                projectId,
                workspaceId
        );

        return ProjectResponse.from(project);
    }

    @Transactional
    public ProjectResponse updateProject(
            Long userId,
            Long workspaceId,
            Long projectId,
            ProjectUpdateRequest request
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        Project project = getProjectInWorkspace(
                projectId,
                workspaceId
        );

        project.update(
                request.name(),
                request.description()
        );

        return ProjectResponse.from(project);
    }

    @Transactional
    public ProjectResponse updateProjectStatus(
            Long userId,
            Long workspaceId,
            Long projectId,
            ProjectStatusUpdateRequest request
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        Project project = getProjectInWorkspace(
                projectId,
                workspaceId
        );

        project.updateStatus(request.status());

        return ProjectResponse.from(project);
    }

    @Transactional
    public void deleteProject(
            Long userId,
            Long workspaceId,
            Long projectId
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        Project project = getProjectInWorkspace(
                projectId,
                workspaceId
        );

        projectRepository.delete(project);
    }

    private Project getProjectInWorkspace(
            Long projectId,
            Long workspaceId
    ) {
        return projectRepository.findByIdAndWorkspaceId(
                        projectId,
                        workspaceId
                )
                .orElseThrow(() -> new BusinessException(ErrorCode.PROJECT_NOT_FOUND));
    }

    private void validateWorkspaceExists(Long workspaceId) {
        boolean existsWorkspace = workspaceRepository.existsById(workspaceId);

        if (!existsWorkspace) {
            throw new BusinessException(ErrorCode.WORKSPACE_NOT_FOUND);
        }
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