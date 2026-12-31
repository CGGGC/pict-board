package com.pict.board.controller;

import com.pict.board.dto.ApiResponse;
import com.pict.board.dto.CommentResponse;
import com.pict.board.dto.CommentWriteRequest;
import com.pict.board.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.pict.board.config.SecurityConfig.AUTHENTICATED_USER_ID;

@RestController
@RequestMapping("/api/boards/{boardId}/comments")
@RequiredArgsConstructor
public class CommentController {

	private final CommentService comments;

	@GetMapping
	public ApiResponse<List<CommentResponse>> list(
			@RequestAttribute(AUTHENTICATED_USER_ID) Long userId, @PathVariable Long boardId) {
		return ApiResponse.success(comments.list(userId, boardId));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ApiResponse<CommentResponse> create(@RequestAttribute(AUTHENTICATED_USER_ID) Long userId,
			@PathVariable Long boardId, @Valid @RequestBody CommentWriteRequest request) {
		return ApiResponse.success(comments.create(userId, boardId, null, request.content()));
	}

	@PostMapping("/{commentId}/replies")
	@ResponseStatus(HttpStatus.CREATED)
	public ApiResponse<CommentResponse> reply(@RequestAttribute(AUTHENTICATED_USER_ID) Long userId,
			@PathVariable Long boardId, @PathVariable Long commentId, @Valid @RequestBody CommentWriteRequest request) {
		return ApiResponse.success(comments.create(userId, boardId, commentId, request.content()));
	}

	@PutMapping("/{commentId}")
	public ApiResponse<CommentResponse> update(@RequestAttribute(AUTHENTICATED_USER_ID) Long userId,
			@PathVariable Long boardId, @PathVariable Long commentId, @Valid @RequestBody CommentWriteRequest request) {
		return ApiResponse.success(comments.update(userId, boardId, commentId, request.content()));
	}

	@DeleteMapping("/{commentId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@RequestAttribute(AUTHENTICATED_USER_ID) Long userId,
			@PathVariable Long boardId, @PathVariable Long commentId) {
		comments.delete(userId, boardId, commentId);
	}
}
