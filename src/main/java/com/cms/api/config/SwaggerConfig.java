package com.cms.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    private static final String SECURITY_SCHEME_NAME = "BearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CMS Content Management API")
                        .description("""
                                ## CMS 콘텐츠 관리 REST API
                                
                                Spring Boot 4 + Java 25 기반의 콘텐츠 관리 시스템입니다.
                                
                                ### 인증 방법
                                1. `/api/auth/login` 으로 로그인하여 **JWT 토큰**을 발급받습니다.
                                2. 우측 상단 **Authorize** 버튼 클릭 후 `Bearer <토큰값>` 형식으로 입력합니다.
                                
                                ### 테스트 계정
                                | username | password | role |
                                |----------|----------|------|
                                | admin    | password | ADMIN |
                                | user1    | password | USER |
                                | user2    | password | USER |
                                """)
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("CMS API")
                                .email("cms@example.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development")
                ))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT 토큰을 입력하세요. 예: eyJhbGciOiJIUzI1NiJ9...")));
    }
}
