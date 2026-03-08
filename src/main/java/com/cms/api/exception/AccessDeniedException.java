package com.cms.api.exception;

public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) {
        super(message);
    }

    public static AccessDeniedException noPermission() {
        return new AccessDeniedException("해당 콘텐츠에 대한 접근 권한이 없습니다.");
    }
}
