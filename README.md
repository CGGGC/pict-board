# pict-board

Spring Boot와 MySQL로 만든 게시판입니다. 실습 계정으로 전환해 두 팀의 게시글을 검색하고, 소속 팀과 역할에 따라 게시글과 댓글에 접근할 수 있습니다.

프로젝트 버전은 `0.2.0`입니다.

## 주요 기능

- **계정 전환과 인증** — 실습 로그인 API에서 1팀 또는 2팀의 팀장·팀원 계정으로 토큰을 발급받아 이후 API 요청을 인증합니다.
- **게시글** — 로그인한 사용자는 자기 팀에 글을 쓰고, 두 팀의 게시글 목록과 제목 검색 결과를 볼 수 있습니다. 상세 조회와 편집 권한은 아래 표를 따릅니다.
- **페이지 조회** — 검색 조건에 맞는 게시글을 번호 내림차순으로 한 페이지에 최대 10개 반환합니다. [페이지 기능 명세](board/board/docs/페이지%20기능.md)
- **댓글과 대댓글** — A·B 등급은 읽을 수 있는 글에 댓글과 한 단계 대댓글을 달 수 있습니다. 댓글 수정·삭제는 작성자 본인에게 허용합니다. [댓글 기능 명세](board/board/docs/댓글%20기능.md)

| 등급 | 조건 | 게시글 상세 권한 |
| --- | --- | --- |
| A | 게시글 작성자 또는 같은 팀 팀장 | 조회, 수정, 삭제 |
| B | 같은 팀의 다른 글을 보는 팀원 | 조회 |
| C | 다른 팀 사용자 | 상세 접근 불가 |

## 코드 구조

`controller`가 HTTP 요청을 받고, `service`가 권한 확인과 기능 처리를 맡으며, `repository`가 MySQL에 접근합니다.

```text
pict-board/
├── README.md                          # 프로젝트 소개와 실행 방법
├── agents.md                          # 공통 구현·HTTP 응답 규칙과 버전 범위
└── board/board/                       # Gradle 프로젝트 루트
    ├── build.gradle                   # 프로젝트 버전과 의존성
    ├── settings.gradle
    ├── gradlew / gradlew.bat
    ├── gradle/wrapper/
    ├── compose.yaml                   # 실습용 MySQL 서비스
    ├── db/
    │   ├── Dockerfile                 # MySQL 초기화 이미지 구성
    │   └── init.sql                   # 사용자·게시글·댓글 테이블과 실습 계정
    ├── docs/                          # 게시판 권한, 페이지, 댓글 기능과 DB 설계
    └── src/main/
        ├── java/com/pict/board/
        │   ├── BoardApplication.java   # Spring Boot 실행 진입점
        │   ├── config/                  # 토큰 인증 필터 등록
        │   ├── controller/              # 로그인·게시글·댓글 REST API
        │   ├── domain/                  # User, Board, BoardComment 엔티티
        │   ├── dto/                     # 요청·응답 DTO와 공통 ApiResponse
        │   ├── exception/               # API 예외와 공통 오류 처리
        │   ├── repository/              # 데이터 조회와 목록 페이지 처리
        │   └── service/
        │       ├── AuthService.java              # 실습 계정 토큰 발급·검증
        │       ├── BoardPermissionService.java   # 팀·작성자·역할로 게시글 권한 판단
        │       ├── BoardService.java             # 게시글 CRUD, 검색과 페이지 조회
        │       └── CommentService.java           # 댓글·대댓글 CRUD와 작성자 확인
        └── resources/
            └── application.properties  # 앱과 데이터소스 설정
```

## 기술 스택

| 항목 | 버전 |
| --- | --- |
| Java | 17 |
| Spring Boot | 4.2.1 |
| Gradle Wrapper | 9.9.4 |
| Spring Dependency Management | 1.1.7 |
| Spring MVC · Embedded Tomcat | 7.1.1 · 11.0.30 |
| Spring Data JPA · Hibernate ORM | 4.2.1 · 7.4.18.Final |
| Hibernate Validator | 9.1.6.Final |
| MySQL · MySQL Connector/J | 8.x 개발 기준 · 26.10.0 |
| Lombok | 1.18.48 |

## ERD

```mermaid
erDiagram
    user ||..o{ board : writes
    user ||..o{ board_comment : writes
    board ||..o{ board_comment : contains
    board_comment |o..o{ board_comment : has_replies
    user {
        BIGINT user_id PK
        INT team_id "NOT NULL"
        ENUM role "LEADER 또는 MEMBER"
    }
    board {
        BIGINT board_id PK "AUTO_INCREMENT"
        BIGINT author_id FK "NOT NULL"
        VARCHAR(200) title "NOT NULL"
        TEXT content "NOT NULL"
    }
    board_comment {
        BIGINT comment_id PK "AUTO_INCREMENT"
        BIGINT board_id FK "게시글"
        BIGINT author_id FK "작성자"
        BIGINT parent_comment_id FK "원댓글은 NULL"
        TEXT content "NOT NULL"
        DATETIME created_at "작성 시각"
        DATETIME updated_at "수정 시각, NULL 가능"
        DATETIME deleted_at "삭제 시각, NULL 가능"
    }
```

`board_comment`가 추가됐습니다. 댓글과 대댓글은 같은 테이블에 저장하고, 대댓글의 `parent_comment_id`로 원댓글을 연결합니다. 답글이 있는 원댓글을 삭제하면 `deleted_at`을 기록하고 답글을 보존합니다. 게시글을 삭제하면 그 글의 댓글과 대댓글도 외래키 설정에 따라 삭제됩니다. [댓글 DB 설계](board/board/docs/댓글%20DB%20설계.md)

## API

| 메서드 | 경로 | 성공 응답 |
| --- | --- | --- |
| `POST` | `/api/auth/test-login` | `200` · `teamId`, `role`에 해당하는 실습 계정의 토큰 |
| `POST` | `/api/boards/create` | `201` · 생성한 게시글 번호와 `Location` 헤더 |
| `GET` | `/api/boards/list?keyword=&page=1` | `200` · 번호 내림차순으로 최대 10개. 번호, 제목, 작성자 ID와 `X-Total-Pages` 헤더 |
| `GET` | `/api/boards/detail/{boardId}` | `200` · 같은 팀 게시글의 번호, 제목, 본문과 수정·삭제 가능 여부 |
| `PUT` | `/api/boards/update/{boardId}` | `200` · 수정한 글의 상세 정보 |
| `DELETE` | `/api/boards/delete/{boardId}` | `204` · 빈 본문 |
| `GET` | `/api/boards/{boardId}/comments` | `200` · 댓글과 대댓글 목록 |
| `POST` | `/api/boards/{boardId}/comments` | `201` · 생성한 댓글 |
| `POST` | `/api/boards/{boardId}/comments/{commentId}/replies` | `201` · 생성한 대댓글 |
| `PUT` | `/api/boards/{boardId}/comments/{commentId}` | `200` · 수정한 댓글 또는 대댓글 |
| `DELETE` | `/api/boards/{boardId}/comments/{commentId}` | `204` · 빈 본문 |

제목과 본문은 공백만으로 채울 수 없습니다. 제목은 최대 200자, 본문은 UTF-8 기준 최대 65,535바이트입니다. JSON 성공 응답에는 `data`, 오류 응답에는 `message`가 들어갑니다. 입력 검증 실패와 잘못된 JSON은 `400`, 대상 게시글이 없으면 `404`를 반환합니다.

게시판 API 요청에는 `Authorization: Bearer <accessToken>` 헤더가 필요합니다. 토큰이 없거나 만료되면 `401`, 인증된 계정에 요청 권한이 없으면 `403`을 반환합니다.

## 로컬 실행

JDK 17과 Docker Compose가 필요합니다. 로컬 저장소 루트에서 `board/board`로 이동한 뒤 PowerShell에서 실행합니다. 비밀번호 두 개는 실습 DB에 사용할 값으로 바꿉니다.

```powershell
Set-Location board/board
$env:DB_PASSWORD = '<실습 DB 비밀번호>'
$env:MYSQL_ROOT_PASSWORD = '<MySQL 관리자 비밀번호>'
docker compose up --build --wait

$env:DB_URL = 'jdbc:mysql://127.0.0.1:3307/board'
$env:DB_USERNAME = 'board'
$env:BOARD_TEST_LOGIN_ENABLED = 'true'
.\gradlew.bat bootRun
```

서버 실행 후 Bruno에서 `http://localhost:8080`을 기준 URL로 사용합니다. `BOARD_TEST_LOGIN_ENABLED`를 켠 상태에서 `POST /api/auth/test-login`에 `teamId`와 `role`을 보내 토큰을 발급받습니다. 토큰은 발급 후 1시간 동안 유효하며, 서버를 재시작하면 다시 발급받아야 합니다.

Compose의 [초기 SQL](board/board/db/init.sql)은 새 볼륨에 사용자, 게시글, 댓글 테이블을 준비합니다. 작성자 정보가 없는 초기 버전 DB는 먼저 게시글에 `author_id`를 적용합니다. [DB 전환 절차](board/board/docs/게시판%20권한%20설계.md#6-db-전환)

사용자와 게시글 테이블이 이미 있는 볼륨에는 댓글 테이블만 추가합니다. [댓글 스키마 적용 절차](board/board/docs/댓글%20DB%20설계.md#스키마-적용)

## 개발 지침과 기능 문서

- 버전별 기능 범위와 공통 API 응답 규칙을 정리했습니다. [개발 지침](agents.md)
- 게시판 기능과 댓글 DB 설계는 앱의 문서 폴더에 있습니다. [기능 및 DB 설계 문서](board/board/docs/)
