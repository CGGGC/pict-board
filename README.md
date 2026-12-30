# pict-board

Spring Boot와 MySQL로 만든 게시판 REST API입니다. v0.0.1은 게시글 작성, 목록·상세 조회, 수정, 삭제를 제공합니다.

## 코드 구조

계층형 아키텍처를 사용합니다. `controller`가 HTTP 요청을 받고, `service`가 게시글 처리와 트랜잭션을 관리하며, `repository`가 MySQL에 접근합니다. `domain`은 게시글 엔티티, `dto`는 API 입출력, `exception`은 공통 오류 응답을 담당합니다.

```text
pict-board/
├── README.md
├── docs/
│   ├── agents.md
│   └── 코드 구조 정리.md
├── build.gradle
├── settings.gradle
├── gradlew / gradlew.bat
├── gradle/wrapper/
└── src/
    └── main/
        ├── java/com/pict/board/
        │   ├── controller/
        │   ├── domain/
        │   ├── dto/
        │   ├── exception/
        │   ├── repository/
        │   └── service/
        └── resources/application.properties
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

Lombok을 사용해 생성자와 getter의 반복 코드를 줄였습니다.

## ERD

```mermaid
erDiagram
    board {
        BIGINT board_id PK "AUTO_INCREMENT"
        VARCHAR(200) title "NOT NULL"
        TEXT content "NOT NULL"
    }
```

## 게시글 API

| 메서드 | 경로 | 성공 응답 |
| --- | --- | --- |
| `POST` | `/api/boards/create` | `201` · 생성한 게시글 번호와 `Location` 헤더 |
| `GET` | `/api/boards/list` | `200` · 번호 내림차순으로 정렬한 게시글 번호와 제목 |
| `GET` | `/api/boards/detail/{boardId}` | `200` · 게시글 번호, 제목, 본문 |
| `PUT` | `/api/boards/update/{boardId}` | `200` · 수정한 게시글 번호, 제목, 본문 |
| `DELETE` | `/api/boards/delete/{boardId}` | `204` · 빈 본문 |

제목과 본문은 공백만으로 채울 수 없습니다. 제목은 최대 200자, 본문은 UTF-8 기준 최대 65,535바이트입니다. JSON 성공 응답에는 `data`, 오류 응답에는 `message`가 들어갑니다. 입력 검증 실패와 잘못된 JSON은 `400`, 대상 게시글이 없으면 `404`를 반환합니다.

## 로컬 실행

JDK 17과 MySQL이 필요합니다. `ddl-auto=validate` 설정을 사용하므로 MySQL에서 테이블을 먼저 준비합니다.

```sql
CREATE DATABASE IF NOT EXISTS board CHARACTER SET utf8mb4;
USE board;

CREATE TABLE IF NOT EXISTS board (
    board_id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    PRIMARY KEY (board_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

실행 환경에 `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`를 설정합니다. DB 계정에는 `board` 데이터베이스의 읽기·쓰기 권한이 필요합니다. PowerShell에서 `gradlew.bat`가 있는 폴더로 이동해 실행합니다.

```powershell
.\gradlew.bat bootRun
```

서버를 실행한 뒤 `POST /api/boards/create`에 `{"title":"첫 게시글","content":"안녕하세요."}`를 JSON으로 보내고 `GET /api/boards/list`에서 등록 결과를 확인할 수 있습니다. Swagger/OpenAPI 설정과 Docker Compose 파일은 남은 작업입니다.

## 개발 지침과 학습 기록

- v0.0.1의 CRUD 구현 범위, 과제 요구사항, 후속 버전 계획을 정리했습니다. [개발 지침](docs/agents.md)
- 게시글 등록 흐름을 따라 Java 생성자와 제네릭, Spring 의존성 주입, 요청 검증, JPA 저장과 잠금을 공부했습니다. [코드 구조 정리](docs/코드%20구조%20정리.md)
