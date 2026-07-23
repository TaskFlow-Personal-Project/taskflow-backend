package com.taskflow.backend.domain.file.dto.response;

import com.taskflow.backend.domain.file.entity.TaskFile;

import java.time.LocalDateTime;

public record TaskFileResponse(
        Long fileId,
        Long taskId,
        Long uploaderId,
        String uploaderName,
        String originalFileName,
        String contentType,
        Long fileSize,
        LocalDateTime createdAt
) {

    public static TaskFileResponse from(TaskFile taskFile) {
        return new TaskFileResponse(
                taskFile.getId(),
                taskFile.getTask().getId(),
                taskFile.getUploader().getId(),
                taskFile.getUploader().getName(),
                taskFile.getOriginalFileName(),
                taskFile.getContentType(),
                taskFile.getFileSize(),
                taskFile.getCreatedAt()
        );
    }
}