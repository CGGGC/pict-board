package com.pict.board.controller;

import com.pict.board.dto.ApiResponse;
import com.pict.board.dto.BoardCreateResponse;
import com.pict.board.dto.BoardDetailResponse;
import com.pict.board.dto.BoardListItem;
import com.pict.board.dto.BoardWriteRequest;
import com.pict.board.service.BoardService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

import static com.pict.board.config.SecurityConfig.AUTHENTICATED_USER_ID;

@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
public class BoardController {

	private final BoardService boardService;

	@PostMapping("/create")
	public ResponseEntity<ApiResponse<BoardCreateResponse>> create(
			@RequestAttribute(AUTHENTICATED_USER_ID) Long userId, @Valid @RequestBody BoardWriteRequest request) {
		Long boardId = boardService.create(userId, request.title(), request.content());
		return ResponseEntity.created(URI.create("/api/boards/detail/" + boardId))
				.body(ApiResponse.success(new BoardCreateResponse(boardId)));
	}

	@GetMapping("/list")
	public ResponseEntity<ApiResponse<List<BoardListItem>>> list(
			@RequestAttribute(AUTHENTICATED_USER_ID) Long userId,
			@RequestParam(name = "keyword", defaultValue = "") @Size(max = 200) String keyword,
			@RequestParam(name = "page", defaultValue = "1") @Min(1) @Max(214_748_365) int page) {
		Page<BoardListItem> result = boardService.list(userId, keyword, page);
		return ResponseEntity.ok()
				.header("X-Total-Pages", Integer.toString(result.getTotalPages()))
				.body(ApiResponse.success(result.getContent()));
	}

	@GetMapping("/detail/{boardId}")
	public ApiResponse<BoardDetailResponse> detail(
			@RequestAttribute(AUTHENTICATED_USER_ID) Long userId, @PathVariable Long boardId) {
		return ApiResponse.success(boardService.detail(userId, boardId));
	}

	@PutMapping("/update/{boardId}")
	public ApiResponse<BoardDetailResponse> update(
			@RequestAttribute(AUTHENTICATED_USER_ID) Long userId,
			@PathVariable Long boardId, @Valid @RequestBody BoardWriteRequest request) {
		return ApiResponse.success(boardService.update(userId, boardId, request.title(), request.content()));
	}

	@DeleteMapping("/delete/{boardId}")
	public ResponseEntity<Void> delete(
			@RequestAttribute(AUTHENTICATED_USER_ID) Long userId, @PathVariable Long boardId) {
		boardService.delete(userId, boardId);
		return ResponseEntity.noContent().build();
	}
}
