package com.pict.board.repository;

import com.pict.board.domain.BoardComment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BoardCommentRepository extends JpaRepository<BoardComment, Long> {

	@EntityGraph(attributePaths = "author")
	@Query("""
			select c from BoardComment c where c.board.boardId = :boardId
			and (c.parentCommentId is null or c.deletedAt is null)
			order by c.commentId
			""")
	List<BoardComment> findThread(Long boardId);

	Optional<BoardComment> findByBoard_BoardIdAndCommentId(Long boardId, Long commentId);
}
