package com.pict.board.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;

import java.nio.charset.StandardCharsets;

public record CommentWriteRequest(@NotBlank(message = "댓글 내용을 입력해 주세요.") String content) {

	@AssertTrue(message = "댓글은 UTF-8 기준 65,535바이트 이하여야 합니다.")
	@JsonIgnore
	public boolean isContentWithinStorageLimit() {
		return content == null || content.getBytes(StandardCharsets.UTF_8).length <= 65_535;
	}
}
