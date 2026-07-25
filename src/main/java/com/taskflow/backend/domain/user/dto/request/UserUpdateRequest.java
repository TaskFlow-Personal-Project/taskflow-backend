package com.taskflow.backend.domain.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "내 정보 수정 요청")
public record UserUpdateRequest(

        @Schema(description = "수정할 이름", example = "홍길동")
        @NotBlank(message = "이름은 필수입니다.")
        String name,

        @Schema(description = "수정할 이메일", example = "new@test.com")
        @NotBlank(message = "이메일은 필수입니다.")
        @Email(message = "이메일 형식이 올바르지 않습니다.")
        String email,

        @Schema(description = "현재 비밀번호", example = "12345678")
        @NotBlank(message = "현재 비밀번호는 필수입니다.")
        String currentPassword
) {
}