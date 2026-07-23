package com.taskflow.backend.domain.comment.service;

import com.taskflow.backend.domain.comment.dto.request.CommentCreateRequest;
import com.taskflow.backend.domain.comment.dto.request.CommentUpdateRequest;
import com.taskflow.backend.domain.comment.dto.response.CommentResponse;
import com.taskflow.backend.domain.comment.entity.Comment;
import com.taskflow.backend.domain.comment.repository.CommentRepository;
import com.taskflow.backend.domain.notification.service.NotificationService;
import com.taskflow.backend.domain.project.entity.Project;
import com.taskflow.backend.domain.project.repository.ProjectRepository;
import com.taskflow.backend.domain.task.entity.Task;
import com.taskflow.backend.domain.task.repository.TaskRepository;
import com.taskflow.backend.domain.user.entity.User;
import com.taskflow.backend.domain.user.repository.UserRepository;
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
public class CommentService {

    private final CommentRepository commentRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public CommentResponse createComment(
            Long userId,
            Long workspaceId,
            Long projectId,
            Long taskId,
            CommentCreateRequest request
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        getProjectInWorkspace(projectId, workspaceId);

        Task task = getTaskInProject(taskId, projectId);

        User writer = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Comment comment = Comment.builder()
                .task(task)
                .writer(writer)
                .content(request.content())
                .build();

        Comment savedComment = commentRepository.save(comment);

        notificationService.createTaskCommentedNotification(
                task.getAssignee(),
                task,
                writer
        );

        return CommentResponse.from(savedComment);
    }

    public List<CommentResponse> getComments(
            Long userId,
            Long workspaceId,
            Long projectId,
            Long taskId
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        getProjectInWorkspace(projectId, workspaceId);

        getTaskInProject(taskId, projectId);

        return commentRepository.findAllByTaskIdOrderByCreatedAtAsc(taskId)
                .stream()
                .map(CommentResponse::from)
                .toList();
    }

    @Transactional
    public CommentResponse updateComment(
            Long userId,
            Long workspaceId,
            Long projectId,
            Long taskId,
            Long commentId,
            CommentUpdateRequest request
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        getProjectInWorkspace(projectId, workspaceId);

        getTaskInProject(taskId, projectId);

        Comment comment = getCommentInTask(commentId, taskId);

        validateCommentWriter(userId, comment);

        comment.updateContent(request.content());

        return CommentResponse.from(comment);
    }

    @Transactional
    public void deleteComment(
            Long userId,
            Long workspaceId,
            Long projectId,
            Long taskId,
            Long commentId
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        getProjectInWorkspace(projectId, workspaceId);

        getTaskInProject(taskId, projectId);

        Comment comment = getCommentInTask(commentId, taskId);

        validateCommentWriter(userId, comment);

        commentRepository.delete(comment);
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

    private Task getTaskInProject(
            Long taskId,
            Long projectId
    ) {
        return taskRepository.findByIdAndProjectId(
                        taskId,
                        projectId
                )
                .orElseThrow(() -> new BusinessException(ErrorCode.TASK_NOT_FOUND));
    }

    private Comment getCommentInTask(
            Long commentId,
            Long taskId
    ) {
        return commentRepository.findByIdAndTaskId(
                        commentId,
                        taskId
                )
                .orElseThrow(() -> new BusinessException(ErrorCode.COMMENT_NOT_FOUND));
    }

    private void validateCommentWriter(
            Long userId,
            Comment comment
    ) {
        if (!comment.getWriter().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.COMMENT_WRITER_ONLY);
        }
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