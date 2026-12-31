package com.pict.board.repository;

import com.pict.board.domain.Board;
import com.pict.board.dto.BoardListItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BoardRepository extends JpaRepository<Board, Long> {

	@Query(value = """
			select new com.pict.board.dto.BoardListItem(b.boardId, b.title, b.author.userId)
			from Board b
			where :keyword = '' or locate(lower(:keyword), lower(b.title)) > 0
			order by b.boardId desc
			""", countQuery = """
			select count(b) from Board b
			where :keyword = '' or locate(lower(:keyword), lower(b.title)) > 0
			""")
	Page<BoardListItem> search(@Param("keyword") String keyword, Pageable pageable);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Board> findForUpdateByBoardId(Long boardId);
}
