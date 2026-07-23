package com.taskflow.backend.domain.comment.controller;

import com.taskflow.backend.domain.comment.dto.request.CommentCreateRequest;
import com.taskflow.backend.domain.comment.dto.request.CommentUpdateRequest;
import com.taskflow.backend.domain.comment.dto.response.CommentResponse;
import com.taskflow.backend.domain.comment.service.CommentService;
import com.taskflow.backend.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Comment API", description = "태스크 댓글 생성, 조회, 수정, 삭제 API")
@RestController
@RequestMapping("/api/workspaces/{workspaceId}/projects/{projectId}/tasks/{taskId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @Operation(summary = "댓글 생성", description = "태스크에 댓글을 작성합니다. 워크스페이스 멤버만 작성할 수 있습니다.")
    @PostMapping
    public ApiResponse<CommentResponse> createComment(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Parameter(description = "태스크 ID", example = "1")
            @PathVariable Long taskId,
            @Valid @RequestBody CommentCreateRequest request
    ) {
        return ApiResponse.onSuccess(
                commentService.createComment(
                        userId,
                        workspaceId,
                        projectId,
                        taskId,
                        request
                )
        );
    }

    @Operation(summary = "댓글 목록 조회", description = "태스크에 작성된 댓글 목록을 생성일 오름차순으로 조회합니다.")
    @GetMapping
    public ApiResponse<List<CommentResponse>> getComments(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Parameter(description = "태스크 ID", example = "1")
            @PathVariable Long taskId
    ) {
        return ApiResponse.onSuccess(
                commentService.getComments(
                        userId,
                        workspaceId,
                        projectId,
                        taskId
                )
        );
    }

    @Operation(summary = "댓글 수정", description = "댓글 내용을 수정합니다. 댓글 작성자만 수정할 수 있습니다.")
    @PatchMapping("/{commentId}")
    public ApiResponse<CommentResponse> updateComment(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Parameter(description = "태스크 ID", example = "1")
            @PathVariable Long taskId,
            @Parameter(description = "댓글 ID", example = "1")
            @PathVariable Long commentId,
            @Valid @RequestBody CommentUpdateRequest request
    ) {
        return ApiResponse.onSuccess(
                commentService.updateComment(
                        userId,
                        workspaceId,
                        projectId,
                        taskId,
                        commentId,
                        request
                )
        );
    }

    @Operation(summary = "댓글 삭제", description = "댓글을 삭제합니다. 댓글 작성자만 삭제할 수 있습니다.")
    @DeleteMapping("/{commentId}")
    public ApiResponse<Void> deleteComment(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "워크스페이스 ID", example = "1")
            @PathVariable Long workspaceId,
            @Parameter(description = "프로젝트 ID", example = "1")
            @PathVariable Long projectId,
            @Parameter(description = "태스크 ID", example = "1")
            @PathVariable Long taskId,
            @Parameter(description = "댓글 ID", example = "1")
            @PathVariable Long commentId
    ) {
        commentService.deleteComment(
                userId,
                workspaceId,
                projectId,
                taskId,
                commentId
        );

        return ApiResponse.onSuccess(null);
    }
}