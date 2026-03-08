package com.cms.api.dto;

import com.cms.api.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

public class AuthDto {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "로그인 요청")
    public static class LoginRequest {

        @Schema(description = "사용자 아이디", example = "user1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "아이디는 필수입니다.")
        private String username;

        @Schema(description = "비밀번호", example = "password", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "비밀번호는 필수입니다.")
        private String password;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "회원가입 요청")
    public static class RegisterRequest {

        @Schema(description = "사용자 아이디 (3~50자)", example = "newuser", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "아이디는 필수입니다.")
        @Size(min = 3, max = 50, message = "아이디는 3~50자 사이여야 합니다.")
        private String username;

        @Schema(description = "비밀번호 (최소 6자)", example = "password123", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "비밀번호는 필수입니다.")
        @Size(min = 6, message = "비밀번호는 최소 6자 이상이어야 합니다.")
        private String password;

        @Schema(description = "사용자 권한 (USER 또는 ADMIN, 기본값: USER)", example = "USER")
        private User.Role role = User.Role.USER;
    }

    @Getter
    @Builder
    @Schema(description = "JWT 토큰 응답")
    public static class TokenResponse {

        @Schema(description = "JWT 액세스 토큰", example = "eyJhbGciOiJIUzI1NiJ9...")
        private String accessToken;

        @Schema(description = "토큰 타입", example = "Bearer")
        private String tokenType;

        @Schema(description = "사용자 아이디", example = "user1")
        private String username;

        @Schema(description = "사용자 권한", example = "USER")
        private String role;
    }

    @Getter
    @Builder
    @Schema(description = "사용자 정보 응답")
    public static class UserResponse {

        @Schema(description = "사용자 ID", example = "2")
        private Long id;

        @Schema(description = "사용자 아이디", example = "user1")
        private String username;

        @Schema(description = "사용자 권한", example = "USER")
        private String role;

        public static UserResponse from(User user) {
            return UserResponse.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .role(user.getRole().name())
                    .build();
        }
    }
}
