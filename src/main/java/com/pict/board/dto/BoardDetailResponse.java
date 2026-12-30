package com.pict.board.dto;

import com.pict.board.domain.Board;

public record BoardDetailResponse(Long boardId, String title, String content) {

	public static BoardDetailResponse from(Board board) {
		return new BoardDetailResponse(board.getBoardId(), board.getTitle(), board.getContent());
	}
}
