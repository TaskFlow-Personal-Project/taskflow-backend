package com.taskflow.backend.domain.workspace.service;

import com.taskflow.backend.domain.user.entity.User;
import com.taskflow.backend.domain.user.repository.UserRepository;
import com.taskflow.backend.domain.workspace.dto.request.WorkspaceCreateRequest;
import com.taskflow.backend.domain.workspace.dto.request.WorkspaceInviteRequest;
import com.taskflow.backend.domain.workspace.dto.request.WorkspaceUpdateRequest;
import com.taskflow.backend.domain.workspace.dto.response.WorkspaceMemberResponse;
import com.taskflow.backend.domain.workspace.dto.response.WorkspaceResponse;
import com.taskflow.backend.domain.workspace.entity.Workspace;
import com.taskflow.backend.domain.workspace.entity.WorkspaceMember;
import com.taskflow.backend.domain.workspace.entity.WorkspaceRole;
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
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final UserRepository userRepository;

    @Transactional
    public WorkspaceResponse createWorkspace(
            Long userId,
            WorkspaceCreateRequest request
    ) {
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Workspace workspace = Workspace.builder()
                .name(request.getName())
                .description(request.getDescription())
                .owner(owner)
                .build();

        Workspace savedWorkspace = workspaceRepository.save(workspace);

        WorkspaceMember workspaceMember = WorkspaceMember.builder()
                .workspace(savedWorkspace)
                .user(owner)
                .role(WorkspaceRole.OWNER)
                .build();

        workspaceMemberRepository.save(workspaceMember);

        return WorkspaceResponse.from(savedWorkspace);
    }

    public List<WorkspaceResponse> getMyWorkspaces(Long userId) {
        return workspaceMemberRepository.findAllByUserId(userId)
                .stream()
                .map(WorkspaceMember::getWorkspace)
                .map(WorkspaceResponse::from)
                .toList();
    }

    public WorkspaceResponse getWorkspace(
            Long userId,
            Long workspaceId
    ) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new BusinessException(ErrorCode.WORKSPACE_NOT_FOUND));

        validateWorkspaceMember(userId, workspaceId);

        return WorkspaceResponse.from(workspace);
    }

    @Transactional
    public WorkspaceResponse updateWorkspace(
            Long userId,
            Long workspaceId,
            WorkspaceUpdateRequest request
    ) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new BusinessException(ErrorCode.WORKSPACE_NOT_FOUND));

        validateWorkspaceOwner(userId, workspaceId);

        workspace.update(
                request.getName(),
                request.getDescription()
        );

        return WorkspaceResponse.from(workspace);
    }

    @Transactional
    public void deleteWorkspace(
            Long userId,
            Long workspaceId
    ) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new BusinessException(ErrorCode.WORKSPACE_NOT_FOUND));

        validateWorkspaceOwner(userId, workspaceId);

        workspaceMemberRepository.deleteAllByWorkspaceId(workspaceId);

        workspaceRepository.delete(workspace);
    }

    @Transactional
    public WorkspaceMemberResponse inviteMember(
            Long userId,
            Long workspaceId,
            WorkspaceInviteRequest request
    ) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new BusinessException(ErrorCode.WORKSPACE_NOT_FOUND));

        validateWorkspaceOwner(userId, workspaceId);

        User invitedUser = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        boolean alreadyMember = workspaceMemberRepository.existsByWorkspaceIdAndUserId(
                workspaceId,
                invitedUser.getId()
        );

        if (alreadyMember) {
            throw new BusinessException(ErrorCode.WORKSPACE_MEMBER_ALREADY_EXISTS);
        }

        WorkspaceMember workspaceMember = WorkspaceMember.builder()
                .workspace(workspace)
                .user(invitedUser)
                .role(WorkspaceRole.MEMBER)
                .build();

        WorkspaceMember savedWorkspaceMember =
                workspaceMemberRepository.save(workspaceMember);

        return WorkspaceMemberResponse.from(savedWorkspaceMember);
    }

    public List<WorkspaceMemberResponse> getWorkspaceMembers(
            Long userId,
            Long workspaceId
    ) {
        if (!workspaceRepository.existsById(workspaceId)) {
            throw new BusinessException(ErrorCode.WORKSPACE_NOT_FOUND);
        }

        validateWorkspaceMember(userId, workspaceId);

        return workspaceMemberRepository.findAllByWorkspaceId(workspaceId)
                .stream()
                .map(WorkspaceMemberResponse::from)
                .toList();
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

    private void validateWorkspaceOwner(
            Long userId,
            Long workspaceId
    ) {
        boolean isOwner = workspaceMemberRepository.existsByWorkspaceIdAndUserIdAndRole(
                workspaceId,
                userId,
                WorkspaceRole.OWNER
        );

        if (!isOwner) {
            throw new BusinessException(ErrorCode.WORKSPACE_OWNER_ONLY);
        }
    }
}