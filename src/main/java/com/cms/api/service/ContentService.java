package com.cms.api.service;

import com.cms.api.dto.ContentDto;
import com.cms.api.entity.Content;
import com.cms.api.entity.User;
import com.cms.api.exception.AccessDeniedException;
import com.cms.api.exception.ResourceNotFoundException;
import com.cms.api.repository.ContentRepository;
import com.cms.api.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContentService {

    private final ContentRepository contentRepository;

    @Transactional
    public ContentDto.Response createContent(ContentDto.CreateRequest request) {
        Content content = Content.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .viewCount(0L)
                .build();

        Content saved = contentRepository.save(content);
        log.info("Content created: id={}, title={}", saved.getId(), saved.getTitle());
        return ContentDto.Response.from(saved);
    }

    @Transactional(readOnly = true)
    public Page<ContentDto.ListResponse> getContents(String keyword, Pageable pageable) {
        Page<Content> contents;
        if (StringUtils.hasText(keyword)) {
            contents = contentRepository.findByKeyword(keyword, pageable);
        } else {
            contents = contentRepository.findAll(pageable);
        }
        return contents.map(ContentDto.ListResponse::from);
    }

    @Transactional
    public ContentDto.Response getContent(Long id) {
        Content content = contentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.ofContent(id));

        content.incrementViewCount();
        return ContentDto.Response.from(content);
    }

    @Transactional
    public ContentDto.Response updateContent(Long id, ContentDto.UpdateRequest request) {
        Content content = contentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.ofContent(id));

        checkPermission(content);

        content.setTitle(request.getTitle());
        content.setDescription(request.getDescription());

        log.info("Content updated: id={}, by={}", id, getCurrentUsername());
        return ContentDto.Response.from(content);
    }

    @Transactional
    public void deleteContent(Long id) {
        Content content = contentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.ofContent(id));

        checkPermission(content);

        contentRepository.delete(content);
        log.info("Content deleted: id={}, by={}", id, getCurrentUsername());
    }

    /**
     * 수정/삭제 권한 검사
     * - ADMIN: 모든 콘텐츠 가능
     * - USER: 본인이 작성한 콘텐츠만 가능
     */
    private void checkPermission(Content content) {
        CustomUserDetails currentUser = getCurrentUserDetails();

        boolean isAdmin = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !content.getCreatedBy().equals(currentUser.getUsername())) {
            throw AccessDeniedException.noPermission();
        }
    }

    private CustomUserDetails getCurrentUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (CustomUserDetails) authentication.getPrincipal();
    }

    private String getCurrentUsername() {
        return getCurrentUserDetails().getUsername();
    }
}
