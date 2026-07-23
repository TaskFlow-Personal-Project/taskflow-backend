package com.taskflow.backend.domain.notification.service;

import com.taskflow.backend.domain.notification.dto.response.NotificationResponse;
import com.taskflow.backend.domain.notification.entity.Notification;
import com.taskflow.backend.domain.notification.entity.NotificationType;
import com.taskflow.backend.domain.notification.repository.NotificationRepository;
import com.taskflow.backend.domain.task.entity.Task;
import com.taskflow.backend.domain.user.entity.User;
import com.taskflow.backend.global.exception.BusinessException;
import com.taskflow.backend.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public void createTaskAssignedNotification(
            User receiver,
            Task task
    ) {
        if (receiver == null) {
            return;
        }

        Notification notification = Notification.builder()
                .receiver(receiver)
                .task(task)
                .type(NotificationType.TASK_ASSIGNED)
                .message("새로운 태스크 담당자로 지정되었습니다: " + task.getTitle())
                .build();

        notificationRepository.save(notification);
    }

    @Transactional
    public void createTaskCommentedNotification(
            User receiver,
            Task task,
            User writer
    ) {
        if (receiver == null) {
            return;
        }

        if (writer != null && receiver.getId().equals(writer.getId())) {
            return;
        }

        Notification notification = Notification.builder()
                .receiver(receiver)
                .task(task)
                .type(NotificationType.TASK_COMMENTED)
                .message("담당 태스크에 댓글이 작성되었습니다: " + task.getTitle())
                .build();

        notificationRepository.save(notification);
    }

    public List<NotificationResponse> getMyNotifications(Long userId) {
        return notificationRepository.findAllByReceiverIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @Transactional
    public NotificationResponse readNotification(
            Long userId,
            Long notificationId
    ) {
        Notification notification = notificationRepository.findByIdAndReceiverId(
                        notificationId,
                        userId
                )
                .orElseThrow(() -> new BusinessException(ErrorCode.NOTIFICATION_NOT_FOUND));

        notification.read();

        return NotificationResponse.from(notification);
    }
}