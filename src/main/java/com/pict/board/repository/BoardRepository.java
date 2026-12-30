package com.pict.board.repository;

import com.pict.board.domain.Board;
import com.pict.board.dto.BoardListItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface BoardRepository extends JpaRepository<Board, Long> {

	List<BoardListItem> findAllByOrderByBoardIdDesc();

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Board> findForUpdateByBoardId(Long boardId);
}
