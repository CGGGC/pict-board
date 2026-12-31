# 게시판 개발 지침

## 프로젝트 기술 스택

| 항목 | 기술 |
| --- | --- |
| 언어 | Java 17 |
| 프레임워크 | Spring Boot 4.2.1 |
| 빌드 도구 | Gradle |
| 웹 서버 | Embedded Tomcat |
| 데이터베이스 | MySQL 8.x |
| 데이터 접근 | Spring Data JPA |
| 라이브러리 | Lombok |
| 컨테이너 환경 | Docker Compose |

## 개발 환경

- Gradle 프로젝트 루트는 `build.gradle`과 `gradlew.bat`가 있는 폴더다. 로컬 실습 폴더에서는 `board/board`가 Gradle 프로젝트 루트다.
- HTTP API를 수동으로 테스트할 때는 Bruno를 사용해 응답 상태 코드, 헤더, JSON 본문을 확인한다.

## 구현 규칙

- 게시판 만들기 과제의 요구사항을 따른다. 게시글 CRUD는 REST API로 구현하고 `config`, `controller`, `domain`, `dto`, `exception`, `repository`, `service`로 역할을 나눈다.
- Lombok으로 반복 코드를 줄이고 공통 응답과 예외 처리 방식을 적용한다.
- ERD를 먼저 작성하고 사용자가 직접 실행할 Docker Compose 설정을 작성한다. Swagger로 API를 문서화한다.
- 컨테이너 실행, 샘플 데이터 등록, 기능 확인은 사용자가 직접 진행한다.

## 공통 HTTP 응답

- JSON 본문이 있는 API 응답에는 `ApiResponse<T>`를 사용한다. 성공은 `ApiResponse.success(...)`로 `{"data": ...}`를, 오류는 `ApiResponse.error(...)`로 `{"message": "..."}`를 반환한다. 값이 `null`인 필드는 JSON에서 생략한다. 조회 결과가 빈 목록이면 `{"data": []}`를 반환한다.
- 컨트롤러에서 발생한 API 예외는 `ApiExceptionHandler`에서 상태 코드와 메시지로 변환한다. 인증 필터에서 반환하는 오류에도 같은 JSON 형식을 적용한다.

| 상태 코드 | 사용 기준 |
| --- | --- |
| `200 OK` | 조회, 수정, 실습 계정 로그인 성공. `data`에 결과를 담는다. |
| `201 Created` | 게시글, 댓글, 대댓글 생성 성공. `data`에 생성 결과를 담는다. |
| `204 No Content` | 게시글 또는 댓글 삭제 성공. 응답 본문은 비운다. |
| `400 Bad Request` | 입력값 검증 실패, 요청 파라미터 형식 오류, 잘못된 JSON |
| `401 Unauthorized` | 인증 실패. `WWW-Authenticate: Bearer` 헤더를 포함한다. |
| `403 Forbidden` | 인증된 사용자의 권한 부족. `{"message": "권한이 없습니다."}`를 반환한다. |
| `404 Not Found` | 요청한 게시글이나 댓글이 존재하지 않음 |

- 게시글 생성 응답의 `Location` 헤더에는 새 글의 상세 조회 경로를 담는다. 게시글 목록 응답의 `X-Total-Pages` 헤더에는 현재 검색 조건의 전체 페이지 수를 담는다.
- API 응답 형식을 변경할 때는 코드와 로컬 OpenAPI 명세를 함께 갱신한다.

## 버전별 범위

- `v0.0.1`은 한 사람이 쓰는 게시판이다. 목록에서 게시글을 열어 조회하고, 글을 작성·수정·삭제할 수 있다. `board` 테이블에는 자동 증가 기본키 `board_id`, `title`, `content`를 저장한다.
- `v0.2.0`은 실습 계정 전환, 토큰 인증, 팀별 권한, 검색과 페이지 이동을 제공하고 게시글 상세 화면에 댓글과 대댓글을 추가한다.

## 기능별 문서

- [게시판 화면, 인증 및 권한](board/board/docs/게시판%20권한%20설계.md)
- [페이지 기능](board/board/docs/페이지%20기능.md)
- [댓글과 대댓글 기능](board/board/docs/댓글%20기능.md)
- [댓글 DB 설계](board/board/docs/댓글%20DB%20설계.md)
