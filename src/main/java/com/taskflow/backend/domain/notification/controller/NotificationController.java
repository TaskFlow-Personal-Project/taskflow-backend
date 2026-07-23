package com.taskflow.backend.domain.notification.controller;

import com.taskflow.backend.domain.notification.dto.response.NotificationResponse;
import com.taskflow.backend.domain.notification.service.NotificationService;
import com.taskflow.backend.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Notification API", description = "알림 목록 조회 및 읽음 처리 API")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(summary = "내 알림 목록 조회", description = "현재 로그인한 사용자의 알림 목록을 최신순으로 조회합니다.")
    @GetMapping
    public ApiResponse<List<NotificationResponse>> getMyNotifications(
            @AuthenticationPrincipal Long userId
    ) {
        return ApiResponse.onSuccess(
                notificationService.getMyNotifications(userId)
        );
    }

    @Operation(summary = "알림 읽음 처리", description = "알림을 읽음 상태로 변경합니다. 본인 알림만 처리할 수 있습니다.")
    @PatchMapping("/{notificationId}/read")
    public ApiResponse<NotificationResponse> readNotification(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long notificationId
    ) {
        return ApiResponse.onSuccess(
                notificationService.readNotification(
                        userId,
                        notificationId
                )
        );
    }
}