# TaskFlow Backend

TaskFlow는 워크스페이스 기반의 프로젝트 및 태스크 관리 SaaS를 목표로 구현한 백엔드 프로젝트입니다.

사용자는 워크스페이스를 생성하고 멤버를 초대할 수 있으며, 워크스페이스 안에서 프로젝트, 태스크, 댓글, 파일 첨부, 알림 기능을 사용할 수 있습니다.  
단순 CRUD를 넘어 JWT 인증, Refresh Token, Redis, RBAC, Soft Delete, Optimistic Lock, QueryDSL, Docker Compose 등을 적용하여 실무형 백엔드 구조를 연습하는 것을 목표로 했습니다.

---

## 기술 스택

### Backend

- Java 17
- Spring Boot 3.5.15
- Spring Security
- Spring Data JPA
- Spring Validation
- Spring Data Redis
- QueryDSL
- MySQL
- Redis
- JWT
- Swagger / OpenAPI
- Docker
- Docker Compose

### Database

- MySQL 9.3
- Redis 7.4

### Infra

- Dockerfile
- Docker Compose

---

## 주요 기능

### 인증 / 인가

- 회원가입
- 로그인
- JWT Access Token 발급
- Refresh Token 발급
- Redis 기반 Refresh Token 저장
- Access Token 재발급
- 로그아웃
- 현재 로그인 사용자 조회
- Spring Security 기반 인증 처리
- 인증 실패 / 권한 실패 응답 분리
- ADMIN 권한 기반 RBAC 처리

### Workspace

- 워크스페이스 생성
- 내 워크스페이스 목록 조회
- 워크스페이스 단건 조회
- 워크스페이스 수정
- 워크스페이스 삭제
- 워크스페이스 멤버 초대
- 워크스페이스 멤버 목록 조회
- OWNER 권한 검증

### Project

- 프로젝트 생성
- 프로젝트 목록 조회
- 프로젝트 단건 조회
- 프로젝트 수정
- 프로젝트 상태 변경
- 프로젝트 삭제

### Task

- 태스크 생성
- 태스크 목록 조회
- 태스크 단건 조회
- 태스크 수정
- 태스크 상태 변경
- 태스크 담당자 변경
- 태스크 삭제
- 상태별 검색
- 담당자별 검색
- 키워드 검색
- Pagination
- QueryDSL 기반 동적 검색
- Optimistic Lock 적용

### Comment

- 댓글 생성
- 댓글 목록 조회
- 댓글 수정
- 댓글 삭제
- 작성자 권한 검증

### File

- 태스크 파일 단일 업로드
- 태스크 파일 다중 업로드
- 태스크 파일 목록 조회
- 태스크 파일 다운로드
- 로컬 파일 저장
- Docker volume 기반 파일 저장

### Notification

- 태스크 담당자 지정 알림
- 댓글 작성 알림
- 내 알림 목록 조회
- 알림 읽음 처리

### Common

- Global Exception Handler
- 공통 API 응답 포맷
- Validation
- Soft Delete
- Auditing
- Swagger API 문서화
- Docker Compose 실행 환경 구성

---

## 프로젝트 구조

```text
src/main/java/com/taskflow/backend
├── domain
│   ├── auth
│   ├── comment
│   ├── file
│   ├── notification
│   ├── project
│   ├── task
│   ├── user
│   └── workspace
└── global
    ├── config
    ├── entity
    ├── exception
    ├── response
    └── security
```

---

## 아키텍처 구조

TaskFlow Backend는 Layered Architecture 기반으로 구성했습니다.

```text
Controller
   ↓
Service
   ↓
Repository
   ↓
Database
```

각 계층의 역할은 다음과 같습니다.

| Layer | 역할 |
| --- | --- |
| Controller | HTTP 요청/응답 처리, 인증 사용자 식별 |
| Service | 비즈니스 로직 처리, 권한 검증, 도메인 간 협력 |
| Repository | 데이터베이스 접근 |
| Entity | 도메인 모델 및 연관관계 표현 |
| DTO | 요청/응답 데이터 전달 |

공통 예외 처리, 인증/인가, 응답 포맷, Auditing 등은 `global` 패키지에서 관리합니다.

---

## ERD

현재 주요 도메인은 다음과 같은 관계를 가집니다.

```text
User
 ├── WorkspaceMember
 ├── Project Creator
 ├── Task Creator
 ├── Task Assignee
 ├── Comment Writer
 └── Notification Receiver

Workspace
 ├── WorkspaceMember
 └── Project

Project
 └── Task

Task
 ├── Comment
 ├── TaskFile
 └── Notification
```

ERD 이미지는 추후 추가 예정입니다.

---

## API 응답 형식

### 성공 응답

```json
{
  "code": "COMMON200",
  "message": "요청에 성공했습니다.",
  "data": {}
}
```

### 실패 응답

```json
{
  "code": "COMMON400",
  "message": "잘못된 입력값입니다."
}
```

---

## 실행 전 요구사항

로컬 실행 또는 Docker Compose 실행을 위해 아래 환경이 필요합니다.

- Java 17
- Docker
- Docker Compose
- MySQL
- Redis

Docker Compose로 실행하는 경우 MySQL과 Redis를 직접 설치하지 않아도 됩니다.

---

## 실행 방법

### 1. 로컬 실행

로컬에서 직접 실행하려면 MySQL과 Redis가 먼저 실행되어 있어야 합니다.

프로젝트 루트에 `.env` 파일을 생성합니다.

```properties
DB_URL=jdbc:mysql://127.0.0.1:3308/taskflow
DB_USERNAME=root
DB_PASSWORD=1234

REDIS_HOST=localhost
REDIS_PORT=6379

SERVER_PORT=8080

JWT_SECRET=taskflow-secret-key-taskflow-secret-key-1234567890
JWT_ACCESS_TOKEN_EXPIRATION=3600000
JWT_REFRESH_TOKEN_EXPIRATION=1209600000

FILE_UPLOAD_DIR=uploads
```

애플리케이션 실행:

```bash
./gradlew clean bootRun
```

---

### 2. Docker Compose 실행

Docker Compose를 사용하면 MySQL, Redis, Spring Boot 애플리케이션을 한 번에 실행할 수 있습니다.

```bash
docker compose up -d --build
```

실행 확인:

```bash
docker ps
```

정상 실행 시 아래 컨테이너가 실행됩니다.

```text
taskflow-mysql
taskflow-redis
taskflow-backend
```

종료:

```bash
docker compose down
```

데이터까지 삭제:

```bash
docker compose down -v
```

---

## Swagger API 문서

애플리케이션 실행 후 아래 주소에서 Swagger UI를 확인할 수 있습니다.

```text
http://localhost:8080/swagger-ui/index.html
```

또는

```text
http://localhost:8080/swagger-ui.html
```

---

## 주요 API

### Auth API

| Method | URL | 설명 |
| --- | --- | --- |
| POST | `/api/auth/signup` | 회원가입 |
| POST | `/api/auth/login` | 로그인 |
| POST | `/api/auth/reissue` | Access Token 재발급 |
| POST | `/api/auth/logout` | 로그아웃 |
| GET | `/api/users/me` | 현재 로그인 사용자 조회 |

### Workspace API

| Method | URL | 설명 |
| --- | --- | --- |
| POST | `/api/workspaces` | 워크스페이스 생성 |
| GET | `/api/workspaces` | 내 워크스페이스 목록 조회 |
| GET | `/api/workspaces/{workspaceId}` | 워크스페이스 단건 조회 |
| PATCH | `/api/workspaces/{workspaceId}` | 워크스페이스 수정 |
| DELETE | `/api/workspaces/{workspaceId}` | 워크스페이스 삭제 |
| POST | `/api/workspaces/{workspaceId}/members` | 워크스페이스 멤버 초대 |
| GET | `/api/workspaces/{workspaceId}/members` | 워크스페이스 멤버 목록 조회 |

### Project API

| Method | URL | 설명 |
| --- | --- | --- |
| POST | `/api/workspaces/{workspaceId}/projects` | 프로젝트 생성 |
| GET | `/api/workspaces/{workspaceId}/projects` | 프로젝트 목록 조회 |
| GET | `/api/workspaces/{workspaceId}/projects/{projectId}` | 프로젝트 단건 조회 |
| PATCH | `/api/workspaces/{workspaceId}/projects/{projectId}` | 프로젝트 수정 |
| PATCH | `/api/workspaces/{workspaceId}/projects/{projectId}/status` | 프로젝트 상태 변경 |
| DELETE | `/api/workspaces/{workspaceId}/projects/{projectId}` | 프로젝트 삭제 |

### Task API

| Method | URL | 설명 |
| --- | --- | --- |
| POST | `/api/workspaces/{workspaceId}/projects/{projectId}/tasks` | 태스크 생성 |
| GET | `/api/workspaces/{workspaceId}/projects/{projectId}/tasks` | 태스크 목록 조회 / 검색 |
| GET | `/api/workspaces/{workspaceId}/projects/{projectId}/tasks/{taskId}` | 태스크 단건 조회 |
| PATCH | `/api/workspaces/{workspaceId}/projects/{projectId}/tasks/{taskId}` | 태스크 수정 |
| PATCH | `/api/workspaces/{workspaceId}/projects/{projectId}/tasks/{taskId}/status` | 태스크 상태 변경 |
| PATCH | `/api/workspaces/{workspaceId}/projects/{projectId}/tasks/{taskId}/assignee` | 태스크 담당자 변경 |
| DELETE | `/api/workspaces/{workspaceId}/projects/{projectId}/tasks/{taskId}` | 태스크 삭제 |

### Comment API

| Method | URL | 설명 |
| --- | --- | --- |
| POST | `/api/workspaces/{workspaceId}/projects/{projectId}/tasks/{taskId}/comments` | 댓글 생성 |
| GET | `/api/workspaces/{workspaceId}/projects/{projectId}/tasks/{taskId}/comments` | 댓글 목록 조회 |
| PATCH | `/api/workspaces/{workspaceId}/projects/{projectId}/tasks/{taskId}/comments/{commentId}` | 댓글 수정 |
| DELETE | `/api/workspaces/{workspaceId}/projects/{projectId}/tasks/{taskId}/comments/{commentId}` | 댓글 삭제 |

### File API

| Method | URL | 설명 |
| --- | --- | --- |
| POST | `/api/workspaces/{workspaceId}/projects/{projectId}/tasks/{taskId}/files` | 태스크 파일 단일 업로드 |
| POST | `/api/workspaces/{workspaceId}/projects/{projectId}/tasks/{taskId}/files/multiple` | 태스크 파일 다중 업로드 |
| GET | `/api/workspaces/{workspaceId}/projects/{projectId}/tasks/{taskId}/files` | 태스크 파일 목록 조회 |
| GET | `/api/workspaces/{workspaceId}/projects/{projectId}/tasks/{taskId}/files/{fileId}/download` | 태스크 파일 다운로드 |

### Notification API

| Method | URL | 설명 |
| --- | --- | --- |
| GET | `/api/notifications` | 내 알림 목록 조회 |
| PATCH | `/api/notifications/{notificationId}/read` | 알림 읽음 처리 |

---

## 검색 기능

Task 목록 조회 API는 아래 조건을 조합하여 검색할 수 있습니다.

```text
GET /api/workspaces/{workspaceId}/projects/{projectId}/tasks
```

Query Parameter:

| Parameter | 설명 |
| --- | --- |
| `status` | 태스크 상태 필터 |
| `assigneeId` | 담당자 ID 필터 |
| `keyword` | 제목 / 설명 키워드 검색 |
| `page` | 페이지 번호 |
| `size` | 페이지 크기 |

예시:

```text
GET /api/workspaces/1/projects/1/tasks?status=TODO&assigneeId=2&keyword=API&page=0&size=10
```

---

## 기술적 특징

### JWT + Refresh Token

Access Token과 Refresh Token을 분리하여 인증을 처리했습니다.  
Refresh Token은 Redis에 저장하여 재발급과 로그아웃 처리를 관리했습니다.

### RBAC

사용자 역할을 `USER`, `ADMIN`으로 분리했습니다.  
관리자 전용 API에 Role 기반 접근 제어를 적용했습니다.

### Soft Delete

Workspace, Project, Task, Comment, TaskFile, Notification에는 Soft Delete를 적용했습니다.  
삭제 요청 시 실제 row를 제거하지 않고 `deleted_at` 값을 기록합니다.

### Optimistic Lock

Task 수정, 상태 변경, 담당자 변경, 삭제에는 Optimistic Lock을 적용했습니다.  
동시에 여러 사용자가 같은 Task를 수정하는 상황에서 충돌을 감지할 수 있도록 했습니다.

### QueryDSL

Task 검색 기능은 QueryDSL 기반의 동적 쿼리로 구현했습니다.  
상태, 담당자, 키워드 조건을 선택적으로 조합하여 검색할 수 있습니다.

### Docker Compose

MySQL, Redis, Spring Boot 애플리케이션을 Docker Compose로 한 번에 실행할 수 있도록 구성했습니다.  
파일 업로드 경로는 Docker volume으로 관리합니다.

---

## 개발 중 고민한 점

### Refresh Token 저장 방식

Access Token은 짧은 만료 시간을 가지고, Refresh Token은 Redis에 저장하는 방식으로 구현했습니다.  
이를 통해 로그아웃 시 서버 측에서 Refresh Token을 삭제할 수 있도록 했고, 재발급 요청 시 저장된 Refresh Token과 요청 Token을 비교하여 검증하도록 했습니다.

### Soft Delete 적용

데이터를 실제로 삭제하지 않고 `deleted_at` 값을 기록하는 방식으로 Soft Delete를 적용했습니다.  
삭제된 데이터는 기본 조회에서 제외되도록 Hibernate의 `@SQLRestriction`을 사용했습니다.

### 동시 수정 문제

여러 사용자가 같은 Task를 동시에 수정할 수 있는 상황을 고려하여 Optimistic Lock을 적용했습니다.  
Task Entity에 `@Version` 필드를 추가하고, 충돌 발생 시 공통 예외 응답으로 처리했습니다.

### 검색 조건 증가 문제

초기에는 Spring Data JPA 메서드명으로 검색 조건을 처리했지만, 조건이 늘어날수록 Repository 메서드가 길어지는 문제가 있었습니다.  
이를 해결하기 위해 QueryDSL 기반 Custom Repository로 리팩터링하여 동적 검색 조건을 처리했습니다.

### Docker 실행 환경 분리

로컬 실행 환경에서는 MySQL과 Redis에 `localhost`로 접근하지만, Docker Compose 환경에서는 컨테이너 이름으로 접근해야 했습니다.  
이를 위해 Docker Compose 환경변수에서 DB 주소를 `mysql`, Redis 주소를 `redis`로 분리했습니다.

---

## Docker 구성

```text
docker-compose.yml
├── mysql
├── redis
└── app
```

### MySQL

- Image: `mysql:9.3`
- Port: `3308:3306`
- Database: `taskflow`

### Redis

- Image: `redis:7.4-alpine`
- Port: `6379:6379`

### Spring Boot App

- Port: `8080:8080`
- File Upload Path: `/app/uploads`

---

## 향후 개선 사항

- 테스트 코드 작성
- Prometheus + Grafana 모니터링 구성
- Jenkins CI/CD 구성
- Kubernetes 배포 환경 구성
- 관리자 기능 고도화
- 실시간 알림 기능 확장