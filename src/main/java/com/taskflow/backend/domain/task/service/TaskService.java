package com.taskflow.backend.domain.task.service;

import com.taskflow.backend.domain.notification.service.NotificationService;
import com.taskflow.backend.domain.project.entity.Project;
import com.taskflow.backend.domain.project.repository.ProjectRepository;
import com.taskflow.backend.domain.task.dto.request.TaskAssigneeUpdateRequest;
import com.taskflow.backend.domain.task.dto.request.TaskCreateRequest;
import com.taskflow.backend.domain.task.dto.request.TaskSearchCondition;
import com.taskflow.backend.domain.task.dto.request.TaskStatusUpdateRequest;
import com.taskflow.backend.domain.task.dto.request.TaskUpdateRequest;
import com.taskflow.backend.domain.task.dto.response.TaskResponse;
import com.taskflow.backend.domain.task.entity.Task;
import com.taskflow.backend.domain.task.entity.TaskStatus;
import com.taskflow.backend.domain.task.repository.TaskRepository;
import com.taskflow.backend.domain.user.entity.User;
import com.taskflow.backend.domain.user.repository.UserRepository;
import com.taskflow.backend.domain.workspace.repository.WorkspaceMemberRepository;
import com.taskflow.backend.domain.workspace.repository.WorkspaceRepository;
import com.taskflow.backend.global.exception.BusinessException;
import com.taskflow.backend.global.exception.ErrorCode;
import com.taskflow.backend.global.response.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public TaskResponse createTask(
            Long userId,
            Long workspaceId,
            Long projectId,
            TaskCreateRequest request
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        Project project = getProjectInWorkspace(
                projectId,
                workspaceId
        );

        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        User assignee = getAssigneeIfExists(
                workspaceId,
                request.assigneeId()
        );

        Task task = Task.builder()
                .project(project)
                .creator(creator)
                .assignee(assignee)
                .title(request.title())
                .description(request.description())
                .status(TaskStatus.TODO)
                .dueDate(request.dueDate())
                .build();

        Task savedTask = taskRepository.save(task);

        notificationService.createTaskAssignedNotification(
                savedTask.getAssignee(),
                savedTask
        );

        return TaskResponse.from(savedTask);
    }

    public PageResponse<TaskResponse> getTasks(
            Long userId,
            Long workspaceId,
            Long projectId,
            TaskSearchCondition condition,
            Pageable pageable
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        getProjectInWorkspace(
                projectId,
                workspaceId
        );

        String keyword = condition.keyword() == null
                ? ""
                : condition.keyword();

        Page<Task> tasks = searchTasks(
                projectId,
                condition.status(),
                condition.assigneeId(),
                keyword,
                pageable
        );

        Page<TaskResponse> responsePage = tasks.map(TaskResponse::from);

        return PageResponse.from(responsePage);
    }

    public TaskResponse getTask(
            Long userId,
            Long workspaceId,
            Long projectId,
            Long taskId
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        getProjectInWorkspace(
                projectId,
                workspaceId
        );

        Task task = getTaskInProject(
                taskId,
                projectId
        );

        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse updateTask(
            Long userId,
            Long workspaceId,
            Long projectId,
            Long taskId,
            TaskUpdateRequest request
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        getProjectInWorkspace(
                projectId,
                workspaceId
        );

        Task task = getTaskInProjectWithOptimisticLock(
                taskId,
                projectId
        );

        task.update(
                request.title(),
                request.description(),
                request.dueDate()
        );

        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse updateTaskStatus(
            Long userId,
            Long workspaceId,
            Long projectId,
            Long taskId,
            TaskStatusUpdateRequest request
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        getProjectInWorkspace(
                projectId,
                workspaceId
        );

        Task task = getTaskInProjectWithOptimisticLock(
                taskId,
                projectId
        );

        task.updateStatus(request.status());

        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse updateTaskAssignee(
            Long userId,
            Long workspaceId,
            Long projectId,
            Long taskId,
            TaskAssigneeUpdateRequest request
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        getProjectInWorkspace(
                projectId,
                workspaceId
        );

        Task task = getTaskInProjectWithOptimisticLock(
                taskId,
                projectId
        );

        User assignee = getAssigneeIfExists(
                workspaceId,
                request.assigneeId()
        );

        task.updateAssignee(assignee);

        notificationService.createTaskAssignedNotification(
                assignee,
                task
        );

        return TaskResponse.from(task);
    }

    @Transactional
    public void deleteTask(
            Long userId,
            Long workspaceId,
            Long projectId,
            Long taskId
    ) {
        validateWorkspaceExists(workspaceId);

        validateWorkspaceMember(userId, workspaceId);

        getProjectInWorkspace(
                projectId,
                workspaceId
        );

        Task task = getTaskInProjectWithOptimisticLock(
                taskId,
                projectId
        );

        taskRepository.delete(task);
    }

    private Page<Task> searchTasks(
            Long projectId,
            TaskStatus status,
            Long assigneeId,
            String keyword,
            Pageable pageable
    ) {
        if (status != null && assigneeId != null) {
            return taskRepository.findAllByProjectIdAndStatusAndAssigneeIdAndTitleContaining(
                    projectId,
                    status,
                    assigneeId,
                    keyword,
                    pageable
            );
        }

        if (status != null) {
            return taskRepository.findAllByProjectIdAndStatusAndTitleContaining(
                    projectId,
                    status,
                    keyword,
                    pageable
            );
        }

        if (assigneeId != null) {
            return taskRepository.findAllByProjectIdAndAssigneeIdAndTitleContaining(
                    projectId,
                    assigneeId,
                    keyword,
                    pageable
            );
        }

        return taskRepository.findAllByProjectIdAndTitleContaining(
                projectId,
                keyword,
                pageable
        );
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

    private Task getTaskInProjectWithOptimisticLock(
            Long taskId,
            Long projectId
    ) {
        return taskRepository.findTaskWithOptimisticLock(
                        taskId,
                        projectId
                )
                .orElseThrow(() -> new BusinessException(ErrorCode.TASK_NOT_FOUND));
    }

    private User getAssigneeIfExists(
            Long workspaceId,
            Long assigneeId
    ) {
        if (assigneeId == null) {
            return null;
        }

        User assignee = userRepository.findById(assigneeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        boolean isWorkspaceMember =
                workspaceMemberRepository.existsByWorkspaceIdAndUserId(
                        workspaceId,
                        assigneeId
                );

        if (!isWorkspaceMember) {
            throw new BusinessException(ErrorCode.ASSIGNEE_NOT_WORKSPACE_MEMBER);
        }

        return assignee;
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