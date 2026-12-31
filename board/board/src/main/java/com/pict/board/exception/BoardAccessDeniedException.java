package com.pict.board.exception;

public class BoardAccessDeniedException extends RuntimeException {
	public BoardAccessDeniedException() {
		super("권한이 없습니다.");
	}
}
