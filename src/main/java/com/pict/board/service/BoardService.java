package com.pict.board.service;

import com.pict.board.domain.Board;
import com.pict.board.dto.BoardDetailResponse;
import com.pict.board.dto.BoardListItem;
import com.pict.board.exception.BoardNotFoundException;
import com.pict.board.repository.BoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BoardService {

	private final BoardRepository boardRepository;

	@Transactional
	public Long create(String title, String content) {
		Board board = new Board(title, content);
		return boardRepository.save(board).getBoardId();
	}

	@Transactional(readOnly = true)
	public List<BoardListItem> list() {
		return boardRepository.findAllByOrderByBoardIdDesc();
	}

	@Transactional(readOnly = true)
	public BoardDetailResponse detail(Long boardId) {
		Board board = boardRepository.findById(boardId)
				.orElseThrow(() -> new BoardNotFoundException(boardId));
		return BoardDetailResponse.from(board);
	}

	@Transactional
	public BoardDetailResponse update(Long boardId, String title, String content) {
		Board board = requireBoardForUpdate(boardId);
		board.update(title, content);
		return BoardDetailResponse.from(board);
	}

	@Transactional
	public void delete(Long boardId) {
		boardRepository.delete(requireBoardForUpdate(boardId));
	}

	private Board requireBoardForUpdate(Long boardId) {
		return boardRepository.findForUpdateByBoardId(boardId)
				.orElseThrow(() -> new BoardNotFoundException(boardId));
	}
}
