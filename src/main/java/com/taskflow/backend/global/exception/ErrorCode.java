package com.taskflow.backend.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    INTERNAL_SERVER_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "COMMON500",
            "서버 내부 오류입니다."
    ),

    INVALID_INPUT_VALUE(
            HttpStatus.BAD_REQUEST,
            "COMMON400",
            "잘못된 입력값입니다."
    ),

    DUPLICATE_EMAIL(
            HttpStatus.CONFLICT,
            "USER409",
            "이미 사용 중인 이메일입니다."
    ),

    USER_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "USER404",
            "존재하지 않는 사용자입니다."
    ),

    INVALID_PASSWORD(
            HttpStatus.UNAUTHORIZED,
            "AUTH401_1",
            "비밀번호가 일치하지 않습니다."
    ),

    UNAUTHORIZED(
            HttpStatus.UNAUTHORIZED,
            "AUTH401",
            "인증이 필요합니다."
    ),

    INVALID_REFRESH_TOKEN(
            HttpStatus.UNAUTHORIZED,
            "AUTH402",
            "유효하지 않은 Refresh Token입니다."
    ),

    REFRESH_TOKEN_NOT_FOUND(
            HttpStatus.UNAUTHORIZED,
            "AUTH404",
            "저장된 Refresh Token이 없습니다."
    ),

    FORBIDDEN(
            HttpStatus.FORBIDDEN,
            "AUTH403",
            "접근 권한이 없습니다."
    ),

    WORKSPACE_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "WORKSPACE404",
            "존재하지 않는 워크스페이스입니다."
    ),

    WORKSPACE_ACCESS_DENIED(
            HttpStatus.FORBIDDEN,
            "WORKSPACE403",
            "워크스페이스 접근 권한이 없습니다."
    ),

    WORKSPACE_OWNER_ONLY(
            HttpStatus.FORBIDDEN,
            "WORKSPACE403_1",
            "워크스페이스 OWNER만 요청할 수 있습니다."
    ),

    WORKSPACE_MEMBER_ALREADY_EXISTS(
            HttpStatus.CONFLICT,
            "WORKSPACE409",
            "이미 워크스페이스에 참여 중인 사용자입니다."
    ),

    PROJECT_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "PROJECT404",
            "존재하지 않는 프로젝트입니다."
    ),

    TASK_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "TASK404",
            "존재하지 않는 태스크입니다."
    ),

    ASSIGNEE_NOT_WORKSPACE_MEMBER(
            HttpStatus.BAD_REQUEST,
            "TASK400",
            "담당자는 워크스페이스 멤버여야 합니다."
    ),

    COMMENT_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "COMMENT404",
            "존재하지 않는 댓글입니다."
    ),

    COMMENT_WRITER_ONLY(
            HttpStatus.FORBIDDEN,
            "COMMENT403",
            "댓글 작성자만 요청할 수 있습니다."
    ),

    OPTIMISTIC_LOCK_CONFLICT(
            HttpStatus.CONFLICT,
            "COMMON409",
            "다른 사용자가 먼저 수정했습니다. 다시 조회 후 요청해주세요."
    ),

    FILE_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "FILE404",
            "존재하지 않는 파일입니다."
    ),

    FILE_UPLOAD_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "FILE500",
            "파일 업로드에 실패했습니다."
    ),

    FILE_DOWNLOAD_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "FILE501",
            "파일 다운로드에 실패했습니다."
    ),

    EMPTY_FILE(
            HttpStatus.BAD_REQUEST,
            "FILE400",
            "빈 파일은 업로드할 수 없습니다."
    ),

    NOTIFICATION_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "NOTIFICATION404",
            "존재하지 않는 알림입니다."
    ),

    NOTIFICATION_ACCESS_DENIED(
            HttpStatus.FORBIDDEN,
            "NOTIFICATION403",
            "알림 접근 권한이 없습니다."
    );

    private final HttpStatus status;
    private final String code;
    private final String message;
}