# CMS Content Management API

간단한 CMS 콘텐츠 관리 REST API입니다.

---

## 🛠️ 기술 스택

| 항목 | 버전 |
|------|------|
| Java | 25 (LTS) |
| Spring Boot | 4.0.3 |
| Spring Security | 6.x (Spring Boot 관리) |
| Spring Data JPA | 3.x |
| H2 Database | In-Memory |
| JWT | jjwt 0.12.6 |
| Lombok | 최신 stable |

---

## 🔐 로그인 방식

**JWT(JSON Web Token) Bearer Token 방식**을 채택하였습니다.

- 클라이언트는 `/api/auth/login`에 아이디/비밀번호를 POST하여 JWT 액세스 토큰을 발급받습니다.
- 이후 모든 요청의 `Authorization: Bearer <token>` 헤더에 토큰을 포함합니다.
- Stateless 방식으로 서버에 세션을 저장하지 않습니다.
- 토큰 유효기간: **24시간**

### 선택 이유
- REST API 환경에서 stateless 인증에 적합
- 서버 확장(Scale-out) 시 세션 공유 문제 없음
- 모바일/SPA 클라이언트와의 연동 용이

---

## 📊 DB Schema

### `users` 테이블

```sql
CREATE TABLE users (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    username     VARCHAR(50) NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,
    role         VARCHAR(20) NOT NULL,  -- ADMIN | USER
    created_date TIMESTAMP
);
```

### `contents` 테이블

```sql
CREATE TABLE contents (
    id                 BIGINT PRIMARY KEY AUTO_INCREMENT,
    title              VARCHAR(100) NOT NULL,
    description        TEXT,
    view_count         BIGINT NOT NULL DEFAULT 0,
    created_date       TIMESTAMP,
    created_by         VARCHAR(50) NOT NULL,
    last_modified_date TIMESTAMP,
    last_modified_by   VARCHAR(50)
);
```

`created_by` / `last_modified_by`는 **Spring Data JPA Auditing** (`@CreatedBy`, `@LastModifiedBy`)을 통해 현재 로그인한 사용자명이 자동 기록됩니다.

---

## 🧩 프로젝트 구조

```
src/main/java/com/cms/api/
├── CmsApiApplication.java
├── config/
│   ├── SecurityConfig.java       # Spring Security + JWT 설정
│   └── JpaAuditingConfig.java    # AuditorAware 구현
├── controller/
│   ├── AuthController.java       # 인증 API
│   └── ContentController.java    # 콘텐츠 CRUD API
├── dto/
│   ├── ApiResponse.java          # 공통 응답 wrapper
│   ├── AuthDto.java
│   └── ContentDto.java
├── entity/
│   ├── User.java
│   └── Content.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   ├── AccessDeniedException.java
│   └── DuplicateUsernameException.java
├── repository/
│   ├── UserRepository.java
│   └── ContentRepository.java
├── security/
│   ├── JwtTokenProvider.java
│   ├── JwtAuthenticationFilter.java
│   ├── CustomUserDetails.java
│   └── CustomUserDetailsService.java
└── service/
    ├── AuthService.java
    └── ContentService.java
```

---

## 🚀 실행 방법

### 빌드 및 실행

```bash
./mvnw clean package -DskipTests
java -jar target/cms-api-0.0.1-SNAPSHOT.jar
```

또는

```bash
./mvnw spring-boot:run
```

서버 기동 후 접속: `http://localhost:8080`

주소                                     용도
http://localhost:8080/swagger-ui.htmlAPI 테스트 (로그인, CRUD 전부 가능)
http://localhost:8080/v3/api-docsOpenAPI 스펙 확인

## 👥 초기 테스트 계정

| username | password | role |
|----------|----------|------|
| admin | password | ADMIN |
| user1 | password | USER |
| user2 | password | USER |

---

## 📡 API 명세

### 인증

#### 회원가입
```
POST /api/auth/register
Content-Type: application/json

{
  "username": "newuser",
  "password": "password123",
  "role": "USER"  // 생략 시 USER (ADMIN | USER)
}
```

#### 로그인
```
POST /api/auth/login
Content-Type: application/json

{
  "username": "user1",
  "password": "password"
}
```
→ 응답: `{ "data": { "accessToken": "eyJ...", "tokenType": "Bearer", ... } }`

#### 내 정보 조회
```
GET /api/auth/me
Authorization: Bearer <token>
```

---

### 콘텐츠

#### 콘텐츠 추가
```
POST /api/contents
Authorization: Bearer <token>

{
  "title": "제목",
  "description": "내용"
}
```

#### 콘텐츠 목록 조회 (페이징)
```
GET /api/contents?page=0&size=10&sortBy=createdDate&sortDir=desc&keyword=검색어
Authorization: Bearer <token>
```

| 파라미터 | 기본값 | 설명 |
|---------|--------|------|
| page | 0 | 페이지 번호 (0부터 시작) |
| size | 10 | 페이지 크기 (1~100) |
| sortBy | createdDate | 정렬 기준 필드 |
| sortDir | desc | 정렬 방향 (asc \| desc) |
| keyword | - | 제목/내용 검색 |

#### 콘텐츠 상세 조회
```
GET /api/contents/{id}
Authorization: Bearer <token>
```
→ 조회 시 `view_count` 자동 1 증가

#### 콘텐츠 수정
```
PUT /api/contents/{id}
Authorization: Bearer <token>

{
  "title": "수정된 제목",
  "description": "수정된 내용"
}
```
→ 작성자 본인 또는 ADMIN만 가능 (그 외 403)

#### 콘텐츠 삭제
```
DELETE /api/contents/{id}
Authorization: Bearer <token>
```
→ 작성자 본인 또는 ADMIN만 가능 (그 외 403)

---

## ⚠️ 예외 처리

| 상황 | HTTP Status | 메시지 |
|------|-------------|--------|
| 존재하지 않는 콘텐츠 | 404 Not Found | 콘텐츠를 찾을 수 없습니다. |
| 수정/삭제 권한 없음 | 403 Forbidden | 해당 콘텐츠에 대한 접근 권한이 없습니다. |
| 중복 username | 409 Conflict | 이미 사용 중인 아이디입니다. |
| 잘못된 아이디/비밀번호 | 401 Unauthorized | 아이디 또는 비밀번호가 올바르지 않습니다. |
| 유효성 검증 실패 | 400 Bad Request | 필드별 오류 메시지 반환 |
| 인증 없이 접근 | 401 Unauthorized | - |
| 기타 서버 오류 | 500 Internal Server Error | 서버 오류가 발생했습니다. |

모든 응답은 공통 래퍼로 반환됩니다:
```json
{
  "success": true | false,
  "message": "...",
  "data": { ... },
  "timestamp": "2026-03-06T12:00:00"
}
```

---

## ✅ 접근 권한 정책

| 기능 | USER (본인) | USER (타인) | ADMIN |
|------|:-----------:|:-----------:|:-----:|
| 콘텐츠 조회 | ✅ | ✅ | ✅ |
| 콘텐츠 작성 | ✅ | ✅ | ✅ |
| 콘텐츠 수정 | ✅ | ❌ (403) | ✅ |
| 콘텐츠 삭제 | ✅ | ❌ (403) | ✅ |

---

## 🤖 AI 도구 활용 내역

| 도구 | 활용 방식 |
|------|-----------|
| Claude (Anthropic) |  Spring Boot 3.x + JWT 패턴, 예외 처리 구조, 테스트 코드 작성, README, API_DOCS 등  AI 어시스턴트와 협업하여 작성함 |


