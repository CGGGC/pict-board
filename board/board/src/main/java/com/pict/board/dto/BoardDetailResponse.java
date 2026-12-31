package com.pict.board.dto;

import com.pict.board.domain.Board;

public record BoardDetailResponse(Long boardId, String title, String content, boolean canEdit, boolean canDelete) {

	public static BoardDetailResponse from(Board board, boolean canEdit) {
		return new BoardDetailResponse(board.getBoardId(), board.getTitle(), board.getContent(), canEdit, canEdit);
	}
}
