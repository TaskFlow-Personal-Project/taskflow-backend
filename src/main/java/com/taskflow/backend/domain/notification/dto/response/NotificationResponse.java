package com.taskflow.backend.domain.notification.dto.response;

import com.taskflow.backend.domain.notification.entity.Notification;
import com.taskflow.backend.domain.notification.entity.NotificationType;
import com.taskflow.backend.domain.project.entity.Project;
import com.taskflow.backend.domain.task.entity.Task;
import com.taskflow.backend.domain.workspace.entity.Workspace;
import jakarta.persistence.EntityNotFoundException;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long notificationId,
        Long receiverId,
        Long workspaceId,
        Long projectId,
        Long taskId,
        NotificationType type,
        String message,
        boolean readStatus,
        LocalDateTime createdAt
) {

    public static NotificationResponse from(Notification notification) {
        Long workspaceId = null;
        Long projectId = null;
        Long taskId = null;

        try {
            Task task = notification.getTask();

            if (task != null) {
                taskId = task.getId();

                Project project = task.getProject();

                if (project != null) {
                    projectId = project.getId();

                    Workspace workspace = project.getWorkspace();

                    if (workspace != null) {
                        workspaceId = workspace.getId();
                    }
                }
            }
        } catch (EntityNotFoundException exception) {
            taskId = null;
            projectId = null;
            workspaceId = null;
        }

        return new NotificationResponse(
                notification.getId(),
                notification.getReceiver().getId(),
                workspaceId,
                projectId,
                taskId,
                notification.getType(),
                notification.getMessage(),
                notification.isReadStatus(),
                notification.getCreatedAt()
        );
    }
}