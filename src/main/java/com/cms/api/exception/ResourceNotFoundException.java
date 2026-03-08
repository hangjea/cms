package com.cms.api.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException ofContent(Long id) {
        return new ResourceNotFoundException("콘텐츠를 찾을 수 없습니다. ID: " + id);
    }

    public static ResourceNotFoundException ofUser(String username) {
        return new ResourceNotFoundException("사용자를 찾을 수 없습니다. username: " + username);
    }
}
