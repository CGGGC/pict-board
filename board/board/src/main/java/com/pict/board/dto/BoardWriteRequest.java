package com.pict.board.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public record BoardWriteRequest(
		@NotBlank(message = "제목을 입력해 주세요.")
		@Size(max = 200, message = "제목은 200자 이하여야 합니다.")
		String title,

		@NotBlank(message = "본문을 입력해 주세요.")
		String content
) {

	private static final int MAX_CONTENT_BYTES = 65_535;

	@AssertTrue(message = "본문은 UTF-8 기준 65,535바이트 이하여야 합니다.")
	@JsonIgnore
	public boolean isContentWithinStorageLimit() {
		return content == null || content.getBytes(StandardCharsets.UTF_8).length <= MAX_CONTENT_BYTES;
	}
}
