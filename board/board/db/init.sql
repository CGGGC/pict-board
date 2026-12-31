CREATE TABLE IF NOT EXISTS `user` (
    user_id BIGINT NOT NULL,
    team_id INT NOT NULL,
    role ENUM('LEADER', 'MEMBER') NOT NULL,
    PRIMARY KEY (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `user` (user_id, team_id, role) VALUES
    (1, 1, 'LEADER'),
    (2, 1, 'MEMBER'),
    (3, 2, 'LEADER'),
    (4, 2, 'MEMBER');

CREATE TABLE IF NOT EXISTS board (
    board_id BIGINT NOT NULL AUTO_INCREMENT,
    author_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    PRIMARY KEY (board_id),
    CONSTRAINT fk_board_author FOREIGN KEY (author_id) REFERENCES `user` (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS board_comment (
    comment_id BIGINT NOT NULL AUTO_INCREMENT,
    board_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    parent_comment_id BIGINT NULL,
    content TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NULL,
    deleted_at DATETIME NULL,
    PRIMARY KEY (comment_id),
    INDEX idx_board_comment_board_parent (board_id, parent_comment_id),
    CONSTRAINT fk_board_comment_board FOREIGN KEY (board_id)
        REFERENCES board (board_id) ON DELETE CASCADE,
    CONSTRAINT fk_board_comment_author FOREIGN KEY (author_id)
        REFERENCES `user` (user_id),
    CONSTRAINT fk_board_comment_parent FOREIGN KEY (parent_comment_id)
        REFERENCES board_comment (comment_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
