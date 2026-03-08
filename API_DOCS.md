# CMS API — REST API 문서

> **Base URL**: `http://localhost:8080`  
> **인증 방식**: JWT Bearer Token  
> **Content-Type**: `application/json`

---

## 공통 응답 형식

모든 API는 아래 형식으로 응답합니다.

```json
{
  "success": true,
  "message": "처리 결과 메시지",
  "data": { ... },
  "timestamp": "2026-03-06T12:00:00"
}
```

| 필드 | 타입 | 설명 |
|------|------|------|
| `success` | boolean | 요청 성공 여부 |
| `message` | string | 결과 메시지 (선택) |
| `data` | object/array | 응답 데이터 |
| `timestamp` | datetime | 응답 시각 |

---

## 공통 에러 코드

| HTTP Status | 상황 |
|-------------|------|
| `400 Bad Request` | 유효성 검증 실패, 잘못된 파라미터 |
| `401 Unauthorized` | 인증 토큰 없음 또는 만료 |
| `403 Forbidden` | 권한 없음 (타인 콘텐츠 수정·삭제 시도) |
| `404 Not Found` | 존재하지 않는 리소스 |
| `409 Conflict` | 중복된 사용자 아이디 |
| `500 Internal Server Error` | 서버 오류 |

---

## 인증 (Auth)

### 1. 회원가입

```
POST /api/auth/register
```

**Request Body**

```json
{
  "username": "newuser",
  "password": "password123",
  "role": "USER"
}
```

| 필드 | 필수 | 타입 | 설명 |
|------|:----:|------|------|
| `username` | ✅ | string | 아이디 (3~50자) |
| `password` | ✅ | string | 비밀번호 (최소 6자) |
| `role` | | string | `USER` 또는 `ADMIN` (기본값: `USER`) |

**Response `201 Created`**

```json
{
  "success": true,
  "message": "회원가입이 완료되었습니다.",
  "data": {
    "id": 4,
    "username": "newuser",
    "role": "USER"
  },
  "timestamp": "2026-03-06T12:00:00"
}
```

---

### 2. 로그인

```
POST /api/auth/login
```

**Request Body**

```json
{
  "username": "user1",
  "password": "password"
}
```

**Response `200 OK`**

```json
{
  "success": true,
  "message": "로그인 성공",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyMSIsImlhdCI6...",
    "tokenType": "Bearer",
    "username": "user1",
    "role": "USER"
  },
  "timestamp": "2026-03-06T12:00:00"
}
```

> 💡 이후 모든 요청에 아래 헤더를 포함하세요.  
> `Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...`

---

### 3. 내 정보 조회

```
GET /api/auth/me
Authorization: Bearer {token}
```

**Response `200 OK`**

```json
{
  "success": true,
  "data": {
    "id": 2,
    "username": "user1",
    "role": "USER"
  },
  "timestamp": "2026-03-06T12:00:00"
}
```

---

## 콘텐츠 (Contents)

> 모든 콘텐츠 API는 인증(JWT)이 필요합니다.

### 1. 콘텐츠 추가

```
POST /api/contents
Authorization: Bearer {token}
```

**Request Body**

```json
{
  "title": "공지사항 제목",
  "description": "공지사항 내용입니다."
}
```

| 필드 | 필수 | 타입 | 설명 |
|------|:----:|------|------|
| `title` | ✅ | string | 제목 (최대 100자) |
| `description` | | string | 내용 |

**Response `201 Created`**

```json
{
  "success": true,
  "message": "콘텐츠가 등록되었습니다.",
  "data": {
    "id": 1,
    "title": "공지사항 제목",
    "description": "공지사항 내용입니다.",
    "viewCount": 0,
    "createdDate": "2026-03-06T12:00:00",
    "createdBy": "user1",
    "lastModifiedDate": "2026-03-06T12:00:00",
    "lastModifiedBy": "user1"
  },
  "timestamp": "2026-03-06T12:00:00"
}
```

---

### 2. 콘텐츠 목록 조회 (페이징)

```
GET /api/contents
Authorization: Bearer {token}
```

**Query Parameters**

| 파라미터 | 기본값 | 설명 |
|---------|--------|------|
| `keyword` | (없음) | 제목 또는 내용으로 검색 |
| `page` | `0` | 페이지 번호 (0부터 시작) |
| `size` | `10` | 페이지 크기 (1~100) |
| `sortBy` | `createdDate` | 정렬 기준 필드 |
| `sortDir` | `desc` | 정렬 방향 (`asc` \| `desc`) |

**요청 예시**

```
GET /api/contents?keyword=공지&page=0&size=5&sortBy=createdDate&sortDir=desc
```

**Response `200 OK`**

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 1,
        "title": "공지사항 제목",
        "viewCount": 5,
        "createdDate": "2026-03-06T12:00:00",
        "createdBy": "user1",
        "lastModifiedDate": "2026-03-06T12:00:00"
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 5,
      "sort": { "sorted": true }
    },
    "totalElements": 1,
    "totalPages": 1,
    "last": true,
    "first": true
  },
  "timestamp": "2026-03-06T12:00:00"
}
```

---

### 3. 콘텐츠 상세 조회

```
GET /api/contents/{id}
Authorization: Bearer {token}
```

> 📌 조회할 때마다 `view_count`가 **1씩 증가**합니다.

**Path Parameter**

| 파라미터 | 타입 | 설명 |
|---------|------|------|
| `id` | Long | 콘텐츠 ID |

**Response `200 OK`**

```json
{
  "success": true,
  "data": {
    "id": 1,
    "title": "공지사항 제목",
    "description": "공지사항 내용입니다.",
    "viewCount": 6,
    "createdDate": "2026-03-06T12:00:00",
    "createdBy": "user1",
    "lastModifiedDate": "2026-03-06T12:00:00",
    "lastModifiedBy": "user1"
  },
  "timestamp": "2026-03-06T12:00:00"
}
```

**Error `404 Not Found`**

```json
{
  "success": false,
  "message": "콘텐츠를 찾을 수 없습니다. ID: 999",
  "timestamp": "2026-03-06T12:00:00"
}
```

---

### 4. 콘텐츠 수정

```
PUT /api/contents/{id}
Authorization: Bearer {token}
```

> ⚠️ **작성자 본인 또는 ADMIN만 수정 가능합니다.** 타인이 시도하면 `403` 반환.

**Path Parameter**

| 파라미터 | 타입 | 설명 |
|---------|------|------|
| `id` | Long | 콘텐츠 ID |

**Request Body**

```json
{
  "title": "수정된 제목",
  "description": "수정된 내용입니다."
}
```

**Response `200 OK`**

```json
{
  "success": true,
  "message": "콘텐츠가 수정되었습니다.",
  "data": {
    "id": 1,
    "title": "수정된 제목",
    "description": "수정된 내용입니다.",
    "viewCount": 6,
    "createdDate": "2026-03-06T12:00:00",
    "createdBy": "user1",
    "lastModifiedDate": "2026-03-06T14:00:00",
    "lastModifiedBy": "user1"
  },
  "timestamp": "2026-03-06T14:00:00"
}
```

**Error `403 Forbidden`**

```json
{
  "success": false,
  "message": "해당 콘텐츠에 대한 접근 권한이 없습니다.",
  "timestamp": "2026-03-06T14:00:00"
}
```

---

### 5. 콘텐츠 삭제

```
DELETE /api/contents/{id}
Authorization: Bearer {token}
```

> ⚠️ **작성자 본인 또는 ADMIN만 삭제 가능합니다.** 타인이 시도하면 `403` 반환.

**Path Parameter**

| 파라미터 | 타입 | 설명 |
|---------|------|------|
| `id` | Long | 콘텐츠 ID |

**Response `200 OK`**

```json
{
  "success": true,
  "message": "콘텐츠가 삭제되었습니다.",
  "timestamp": "2026-03-06T14:00:00"
}
```

---

## 권한 정책 요약

| 엔드포인트 | USER (본인) | USER (타인) | ADMIN |
|-----------|:-----------:|:-----------:|:-----:|
| `POST /api/contents` | ✅ | ✅ | ✅ |
| `GET /api/contents` | ✅ | ✅ | ✅ |
| `GET /api/contents/{id}` | ✅ | ✅ | ✅ |
| `PUT /api/contents/{id}` | ✅ | ❌ 403 | ✅ |
| `DELETE /api/contents/{id}` | ✅ | ❌ 403 | ✅ |

---

## Swagger UI

서버 실행 후 아래 주소에서 인터랙티브 API 문서를 확인할 수 있습니다.

| 경로 | 설명 |
|------|------|
| `http://localhost:8080/swagger-ui.html` | Swagger UI (브라우저에서 직접 테스트) |
| `http://localhost:8080/v3/api-docs` | OpenAPI 3.0 스펙 (JSON) |
| `http://localhost:8080/h2-console` | H2 인메모리 DB 콘솔 |

### Swagger UI 사용 방법

1. 서버 기동 후 `http://localhost:8080/swagger-ui.html` 접속
2. `POST /api/auth/login` → **Try it out** → 테스트 계정으로 로그인 → `accessToken` 복사
3. 우측 상단 **Authorize 🔒** 버튼 클릭
4. `Bearer <복사한 토큰>` 입력 후 Authorize
5. 이후 모든 API를 브라우저에서 직접 테스트 가능

### 테스트 계정

| username | password | role |
|----------|----------|------|
| `admin` | `password` | ADMIN |
| `user1` | `password` | USER |
| `user2` | `password` | USER |
