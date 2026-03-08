package com.cms.api.controller;

import com.cms.api.dto.ApiResponse;
import com.cms.api.dto.AuthDto;
import com.cms.api.security.CustomUserDetails;
import com.cms.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Auth", description = "인증 API - 회원가입, 로그인, 내 정보 조회")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "회원가입", description = "새로운 사용자를 등록합니다. role은 USER 또는 ADMIN을 선택할 수 있습니다.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "회원가입 성공"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "유효성 검증 실패"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "이미 사용 중인 아이디")
    })
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthDto.UserResponse>> register(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "회원가입 요청 정보",
                content = @Content(examples = @ExampleObject(value = "{\"username\":\"newuser\",\"password\":\"password123\",\"role\":\"USER\"}"))
            )
            @Valid @RequestBody AuthDto.RegisterRequest request) {
        AuthDto.UserResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("회원가입이 완료되었습니다.", response));
    }

    @Operation(summary = "로그인", description = "아이디/비밀번호로 로그인하여 JWT 액세스 토큰을 발급받습니다.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "로그인 성공 - JWT 토큰 반환"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "아이디 또는 비밀번호 불일치")
    })
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthDto.TokenResponse>> login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "로그인 요청 정보",
                content = @Content(examples = @ExampleObject(value = "{\"username\":\"user1\",\"password\":\"password\"}"))
            )
            @Valid @RequestBody AuthDto.LoginRequest request) {
        AuthDto.TokenResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("로그인 성공", response));
    }

    @Operation(summary = "내 정보 조회", description = "현재 로그인된 사용자의 정보를 조회합니다.",
               security = @SecurityRequirement(name = "BearerAuth"))
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 필요")
    })
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthDto.UserResponse>> getMyInfo(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        AuthDto.UserResponse response = authService.getMyInfo(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
