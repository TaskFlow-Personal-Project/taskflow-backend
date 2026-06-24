package com.taskflow.backend.global.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ResponseCode {

    SUCCESS(HttpStatus.OK, "COMMON200", "요청에 성공했습니다.");

    private final HttpStatus status;
    private final String code;
    private final String message;
}