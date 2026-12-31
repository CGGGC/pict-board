package com.pict.board.service;

import com.pict.board.domain.Board;
import com.pict.board.domain.User;
import com.pict.board.dto.BoardDetailResponse;
import com.pict.board.dto.BoardListItem;
import com.pict.board.exception.BoardNotFoundException;
import com.pict.board.exception.UnauthenticatedException;
import com.pict.board.repository.BoardRepository;
import com.pict.board.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BoardService {

	private final BoardRepository boardRepository;
	private final UserRepository userRepository;
	private final BoardPermissionService permissions;

	@Transactional
	public Long create(Long userId, String title, String content) {
		Board board = new Board(requireUser(userId), title, content);
		return boardRepository.save(board).getBoardId();
	}

	@Transactional(readOnly = true)
	public Page<BoardListItem> list(Long userId, String keyword, int page) {
		requireUser(userId);
		return boardRepository.search(keyword.strip(), PageRequest.of(page - 1, 10));
	}

	@Transactional(readOnly = true)
	public BoardDetailResponse detail(Long userId, Long boardId) {
		User requester = requireUser(userId);
		Board board = requireBoard(boardId);
		BoardPermissionService.Access access = permissions.access(requester, board.getAuthor());
		access.requireRead();
		return BoardDetailResponse.from(board, access == BoardPermissionService.Access.EDIT);
	}

	@Transactional
	public BoardDetailResponse update(Long userId, Long boardId, String title, String content) {
		Board board = requireEditableBoard(userId, boardId);
		board.update(title, content);
		return BoardDetailResponse.from(board, true);
	}

	@Transactional
	public void delete(Long userId, Long boardId) {
		boardRepository.delete(requireEditableBoard(userId, boardId));
	}

	private Board requireEditableBoard(Long userId, Long boardId) {
		User requester = requireUser(userId);
		Board board = requireBoardForUpdate(boardId);
		permissions.access(requester, board.getAuthor()).requireEdit();
		return board;
	}

	Board requireBoard(Long boardId) {
		return boardRepository.findById(boardId).orElseThrow(() -> new BoardNotFoundException(boardId));
	}

	Board requireBoardForUpdate(Long boardId) {
		return boardRepository.findForUpdateByBoardId(boardId).orElseThrow(() -> new BoardNotFoundException(boardId));
	}

	User requireUser(Long userId) {
		return userRepository.findById(userId).orElseThrow(UnauthenticatedException::new);
	}
}
