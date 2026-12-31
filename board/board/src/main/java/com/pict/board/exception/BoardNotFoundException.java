package com.pict.board.exception;

public class BoardNotFoundException extends RuntimeException {

	public BoardNotFoundException(Long boardId) {
		super("게시글을 찾을 수 없습니다. 게시글 번호 " + boardId);
	}
}
