package com.taskflow.backend.domain.notification.dto.response;

import com.taskflow.backend.domain.notification.entity.Notification;
import com.taskflow.backend.domain.notification.entity.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long notificationId,
        Long receiverId,
        Long taskId,
        NotificationType type,
        String message,
        boolean readStatus,
        LocalDateTime createdAt
) {

    public static NotificationResponse from(Notification notification) {
        Long taskId = notification.getTask() == null
                ? null
                : notification.getTask().getId();

        return new NotificationResponse(
                notification.getId(),
                notification.getReceiver().getId(),
                taskId,
                notification.getType(),
                notification.getMessage(),
                notification.isReadStatus(),
                notification.getCreatedAt()
        );
    }
}