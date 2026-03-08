package com.cms.api.controller;

import com.cms.api.dto.ApiResponse;
import com.cms.api.dto.ContentDto;
import com.cms.api.service.ContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Contents", description = "콘텐츠 CRUD API")
@RestController
@RequestMapping("/api/contents")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth")
public class ContentController {

    private final ContentService contentService;

    @Operation(summary = "콘텐츠 추가", description = "새 콘텐츠를 등록합니다. 로그인한 사용자가 자동으로 작성자(createdBy)로 기록됩니다.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "콘텐츠 등록 성공"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "유효성 검증 실패"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 필요")
    })
    @PostMapping
    public ResponseEntity<ApiResponse<ContentDto.Response>> createContent(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "콘텐츠 등록 요청",
                content = @Content(examples = @ExampleObject(value = "{\"title\":\"공지사항 제목\",\"description\":\"공지사항 내용입니다.\"}"))
            )
            @Valid @RequestBody ContentDto.CreateRequest request) {
        ContentDto.Response response = contentService.createContent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("콘텐츠가 등록되었습니다.", response));
    }

    @Operation(summary = "콘텐츠 목록 조회 (페이징)", description = "콘텐츠 목록을 페이징하여 조회합니다. keyword로 제목/내용 검색이 가능합니다.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 파라미터"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 필요")
    })
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ContentDto.ListResponse>>> getContents(
            @Parameter(description = "검색 키워드 (제목 또는 내용)") @RequestParam(required = false) String keyword,
            @Parameter(description = "페이지 번호 (0부터 시작)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "페이지 크기 (1~100)", example = "10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "정렬 기준 필드", example = "createdDate") @RequestParam(defaultValue = "createdDate") String sortBy,
            @Parameter(description = "정렬 방향 (asc | desc)", example = "desc") @RequestParam(defaultValue = "desc") String sortDir) {

        if (page < 0) throw new IllegalArgumentException("페이지 번호는 0 이상이어야 합니다.");
        if (size < 1 || size > 100) throw new IllegalArgumentException("페이지 크기는 1~100 사이여야 합니다.");

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ContentDto.ListResponse> response = contentService.getContents(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "콘텐츠 상세 조회", description = "콘텐츠 상세 정보를 조회합니다. 조회할 때마다 view_count가 1 증가합니다.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 필요"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "콘텐츠 없음")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ContentDto.Response>> getContent(
            @Parameter(description = "콘텐츠 ID", example = "1") @PathVariable Long id) {
        ContentDto.Response response = contentService.getContent(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "콘텐츠 수정", description = "콘텐츠를 수정합니다. **작성자 본인 또는 ADMIN만 가능**합니다.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "수정 성공"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "유효성 검증 실패"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 필요"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "권한 없음 (타인 콘텐츠)"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "콘텐츠 없음")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ContentDto.Response>> updateContent(
            @Parameter(description = "콘텐츠 ID", example = "1") @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "수정 요청 정보",
                content = @Content(examples = @ExampleObject(value = "{\"title\":\"수정된 제목\",\"description\":\"수정된 내용입니다.\"}"))
            )
            @Valid @RequestBody ContentDto.UpdateRequest request) {
        ContentDto.Response response = contentService.updateContent(id, request);
        return ResponseEntity.ok(ApiResponse.success("콘텐츠가 수정되었습니다.", response));
    }

    @Operation(summary = "콘텐츠 삭제", description = "콘텐츠를 삭제합니다. **작성자 본인 또는 ADMIN만 가능**합니다.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "삭제 성공"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 필요"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "권한 없음 (타인 콘텐츠)"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "콘텐츠 없음")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteContent(
            @Parameter(description = "콘텐츠 ID", example = "1") @PathVariable Long id) {
        contentService.deleteContent(id);
        return ResponseEntity.ok(ApiResponse.success("콘텐츠가 삭제되었습니다."));
    }
}
