# 댓글 DB 설계

기존 MySQL 데이터베이스의 `board`와 `user`를 재사용한다. `board_comment` 테이블 하나에 댓글과 대댓글을 저장한다. 화면 동작은 [댓글 기능](댓글%20기능.md)을 따른다.

```mermaid
erDiagram
    board ||--o{ board_comment : "게시글"
    user ||--o{ board_comment : "작성자"
    board_comment o|--o{ board_comment : "부모 댓글과 답글"
```

## `board_comment`

| 컬럼 | 타입 및 제약 | 역할 |
| --- | --- | --- |
| `comment_id` | `BIGINT`, 자동 증가 기본키 | 댓글·대댓글 식별자 |
| `board_id` | `BIGINT NOT NULL`, 외래키 → `board.board_id` | 소속 게시글 |
| `author_id` | `BIGINT NOT NULL`, 외래키 → `user.user_id` | 댓글 작성자 |
| `parent_comment_id` | `BIGINT NULL`, 외래키 → `board_comment.comment_id` | 원댓글은 `NULL`, 대댓글은 원댓글 ID |
| `content` | `TEXT NOT NULL`, `utf8mb4` | 이모지를 포함한 본문 |
| `created_at` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` | 작성 시각 |
| `updated_at` | `DATETIME NULL` | 마지막 수정 시각. 수정 전에는 `NULL` |
| `deleted_at` | `DATETIME NULL` | 삭제 시각. 삭제 전에는 `NULL` |

- 작성자의 표시용 팀과 역할은 `author_id`로 연결된 `user`에서 가져온다.
- 대댓글을 저장할 때 서버는 `parent_comment_id`가 같은 `board_id`의 원댓글을 가리키는지 확인한다.
- 댓글을 삭제하면 `deleted_at`을 기록한다. 삭제된 댓글의 본문과 삭제 시각은 화면에 반환하지 않는다. 답글이 있는 원댓글은 안내 문구를 표시하는 데 쓰고 답글은 계속 조회할 수 있게 한다.
- 게시글을 삭제하면 소속 댓글과 대댓글도 함께 삭제된다.

## 스키마 적용

[초기 스키마](../db/init.sql)는 새 MySQL 볼륨을 초기화할 때 `user`, `board`, `board_comment`를 순서대로 생성한다.

기존 MySQL 볼륨을 사용하는 경우, `board/board`에서 아래 명령으로 실행 중인 MySQL에 접속한다. 접속 후 [초기 스키마](../db/init.sql)의 마지막 `CREATE TABLE IF NOT EXISTS board_comment` 구문만 실행한다.

```powershell
docker compose exec mysql mysql --user=root --password board
```

적용 후 MySQL에서 테이블 정의를 확인한다.

```sql
SHOW CREATE TABLE board_comment;
```

현재 설정은 `ddl-auto=validate`이므로 댓글 엔티티를 포함한 서버를 실행하기 전에 스키마를 적용한다.
