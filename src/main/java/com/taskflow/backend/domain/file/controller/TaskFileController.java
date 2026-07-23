package com.taskflow.backend.domain.file.controller;

import com.taskflow.backend.domain.file.dto.response.TaskFileResponse;
import com.taskflow.backend.domain.file.entity.TaskFile;
import com.taskflow.backend.domain.file.service.TaskFileService;
import com.taskflow.backend.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Tag(name = "Task File API", description = "태스크 파일 업로드, 다중 업로드, 목록 조회, 다운로드 API")
@RestController
@RequestMapping("/api/workspaces/{workspaceId}/projects/{projectId}/tasks/{taskId}/files")
@RequiredArgsConstructor
public class TaskFileController {

    private final TaskFileService taskFileService;

    @Operation(summary = "태스크 파일 단일 업로드", description = "태스크에 파일 1개를 첨부합니다. 워크스페이스 멤버만 업로드할 수 있습니다.")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<TaskFileResponse> uploadFile(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Parameter(description = "태스크 ID", example = "1")
            @PathVariable Long taskId,
            @RequestParam("file") MultipartFile file
    ) {
        return ApiResponse.onSuccess(
                taskFileService.uploadFile(
                        userId,
                        workspaceId,
                        projectId,
                        taskId,
                        file
                )
        );
    }

    @Operation(summary = "태스크 파일 다중 업로드", description = "태스크에 파일 여러 개를 한 번에 첨부합니다. Swagger에서 files 항목에 여러 파일을 선택하면 됩니다.")
    @PostMapping(value = "/multiple", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<List<TaskFileResponse>> uploadFiles(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Parameter(description = "태스크 ID", example = "1")
            @PathVariable Long taskId,
            @RequestParam("files") List<MultipartFile> files
    ) {
        return ApiResponse.onSuccess(
                taskFileService.uploadFiles(
                        userId,
                        workspaceId,
                        projectId,
                        taskId,
                        files
                )
        );
    }

    @Operation(summary = "태스크 파일 목록 조회", description = "태스크에 첨부된 파일 목록을 조회합니다.")
    @GetMapping
    public ApiResponse<List<TaskFileResponse>> getFiles(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Parameter(description = "태스크 ID", example = "1")
            @PathVariable Long taskId
    ) {
        return ApiResponse.onSuccess(
                taskFileService.getFiles(
                        userId,
                        workspaceId,
                        projectId,
                        taskId
                )
        );
    }

    @Operation(summary = "태스크 파일 다운로드", description = "태스크에 첨부된 파일을 다운로드합니다.")
    @GetMapping("/{fileId}/download")
    public ResponseEntity<Resource> downloadFile(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Parameter(description = "태스크 ID", example = "1")
            @PathVariable Long taskId,
            @Parameter(description = "파일 ID", example = "1")
            @PathVariable Long fileId
    ) {
        TaskFile taskFile = taskFileService.getDownloadFile(
                userId,
                workspaceId,
                projectId,
                taskId,
                fileId
        );

        Resource resource = taskFileService.loadFileAsResource(taskFile);

        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename(taskFile.getOriginalFileName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(taskFile.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .body(resource);
    }
}