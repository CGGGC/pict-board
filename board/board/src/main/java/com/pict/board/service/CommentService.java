package com.pict.board.service;

import com.pict.board.domain.BoardComment;
import com.pict.board.dto.CommentResponse;
import com.pict.board.exception.BoardAccessDeniedException;
import com.pict.board.exception.CommentNotFoundException;
import com.pict.board.repository.BoardCommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

	private final BoardService boardService;
	private final BoardPermissionService permissions;
	private final BoardCommentRepository comments;
	private final Clock clock;

	@Transactional(readOnly = true)
	public List<CommentResponse> list(Long userId, Long boardId) {
		var requester = boardService.requireUser(userId);
		var board = boardService.requireBoard(boardId);
		permissions.access(requester, board.getAuthor()).requireRead();

		var thread = comments.findThread(boardId);
		var parentsWithReplies = thread.stream()
				.map(BoardComment::getParentCommentId)
				.filter(Objects::nonNull)
				.collect(Collectors.toSet());
		return thread.stream()
				.filter(comment -> !comment.isDeleted() || parentsWithReplies.contains(comment.getCommentId()))
				.map(comment -> CommentResponse.from(comment, userId))
				.toList();
	}

	@Transactional
	public CommentResponse create(Long userId, Long boardId, Long parentCommentId, String content) {
		// Serialize writes to the same board with board deletion and parent comment changes.
		var board = boardService.requireBoardForUpdate(boardId);
		var requester = boardService.requireUser(userId);
		permissions.access(requester, board.getAuthor()).requireRead();
		if (parentCommentId != null) {
			comments.findByBoard_BoardIdAndCommentId(boardId, parentCommentId)
					.filter(parent -> !parent.isDeleted() && parent.getParentCommentId() == null)
					.orElseThrow(CommentNotFoundException::new);
		}
		var comment = comments.save(new BoardComment(board, requester, parentCommentId, content, now()));
		return CommentResponse.from(comment, userId);
	}

	@Transactional
	public CommentResponse update(Long userId, Long boardId, Long commentId, String content) {
		var comment = requireOwnedComment(userId, boardId, commentId);
		comment.update(content, now());
		return CommentResponse.from(comment, userId);
	}

	@Transactional
	public void delete(Long userId, Long boardId, Long commentId) {
		requireOwnedComment(userId, boardId, commentId).delete(now());
	}

	private BoardComment requireOwnedComment(Long userId, Long boardId, Long commentId) {
		var board = boardService.requireBoardForUpdate(boardId);
		var requester = boardService.requireUser(userId);
		permissions.access(requester, board.getAuthor()).requireRead();
		var comment = comments.findByBoard_BoardIdAndCommentId(boardId, commentId)
				.orElseThrow(CommentNotFoundException::new);
		if (!comment.getAuthor().getUserId().equals(userId)) {
			throw new BoardAccessDeniedException();
		}
		if (comment.isDeleted()) {
			throw new CommentNotFoundException();
		}
		return comment;
	}

	private LocalDateTime now() {
		return LocalDateTime.ofInstant(clock.instant(), ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS);
	}
}
