package com.cms.api.dto;

import com.cms.api.entity.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

public class ContentDto {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "콘텐츠 등록 요청")
    public static class CreateRequest {

        @Schema(description = "콘텐츠 제목 (최대 100자)", example = "공지사항 제목", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "제목은 필수입니다.")
        @Size(max = 100, message = "제목은 최대 100자까지 입력 가능합니다.")
        private String title;

        @Schema(description = "콘텐츠 내용", example = "공지사항 내용입니다.")
        private String description;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "콘텐츠 수정 요청")
    public static class UpdateRequest {

        @Schema(description = "수정할 제목 (최대 100자)", example = "수정된 제목", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "제목은 필수입니다.")
        @Size(max = 100, message = "제목은 최대 100자까지 입력 가능합니다.")
        private String title;

        @Schema(description = "수정할 내용", example = "수정된 내용입니다.")
        private String description;
    }

    @Getter
    @Builder
    @Schema(description = "콘텐츠 상세 응답")
    public static class Response {

        @Schema(description = "콘텐츠 ID", example = "1")
        private Long id;

        @Schema(description = "제목", example = "공지사항 제목")
        private String title;

        @Schema(description = "내용", example = "공지사항 내용입니다.")
        private String description;

        @Schema(description = "조회수", example = "42")
        private Long viewCount;

        @Schema(description = "생성일시", example = "2026-03-06T12:00:00")
        private LocalDateTime createdDate;

        @Schema(description = "작성자", example = "user1")
        private String createdBy;

        @Schema(description = "최종 수정일시", example = "2026-03-06T15:30:00")
        private LocalDateTime lastModifiedDate;

        @Schema(description = "최종 수정자", example = "admin")
        private String lastModifiedBy;

        public static Response from(Content content) {
            return Response.builder()
                    .id(content.getId())
                    .title(content.getTitle())
                    .description(content.getDescription())
                    .viewCount(content.getViewCount())
                    .createdDate(content.getCreatedDate())
                    .createdBy(content.getCreatedBy())
                    .lastModifiedDate(content.getLastModifiedDate())
                    .lastModifiedBy(content.getLastModifiedBy())
                    .build();
        }
    }

    @Getter
    @Builder
    @Schema(description = "콘텐츠 목록 응답 (요약)")
    public static class ListResponse {

        @Schema(description = "콘텐츠 ID", example = "1")
        private Long id;

        @Schema(description = "제목", example = "공지사항 제목")
        private String title;

        @Schema(description = "조회수", example = "42")
        private Long viewCount;

        @Schema(description = "생성일시", example = "2026-03-06T12:00:00")
        private LocalDateTime createdDate;

        @Schema(description = "작성자", example = "user1")
        private String createdBy;

        @Schema(description = "최종 수정일시", example = "2026-03-06T15:30:00")
        private LocalDateTime lastModifiedDate;

        public static ListResponse from(Content content) {
            return ListResponse.builder()
                    .id(content.getId())
                    .title(content.getTitle())
                    .viewCount(content.getViewCount())
                    .createdDate(content.getCreatedDate())
                    .createdBy(content.getCreatedBy())
                    .lastModifiedDate(content.getLastModifiedDate())
                    .build();
        }
    }
}
