package com.pict.board.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(T data, String message) {

	public static <T> ApiResponse<T> success(T data) {
		return new ApiResponse<>(data, null);
	}

	public static ApiResponse<Void> error(String message) {
		return new ApiResponse<>(null, message);
	}
}
