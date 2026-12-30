package com.pict.board.controller;

import com.pict.board.dto.ApiResponse;
import com.pict.board.dto.BoardCreateResponse;
import com.pict.board.dto.BoardDetailResponse;
import com.pict.board.dto.BoardListItem;
import com.pict.board.dto.BoardWriteRequest;
import com.pict.board.service.BoardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
public class BoardController {

	private final BoardService boardService;

	@PostMapping("/create")
	public ResponseEntity<ApiResponse<BoardCreateResponse>> create(@Valid @RequestBody BoardWriteRequest request) {
		Long boardId = boardService.create(request.title(), request.content());
		return ResponseEntity.created(URI.create("/api/boards/detail/" + boardId))
				.body(ApiResponse.success(new BoardCreateResponse(boardId)));
	}

	@GetMapping("/list")
	public ApiResponse<List<BoardListItem>> list() {
		return ApiResponse.success(boardService.list());
	}

	@GetMapping("/detail/{boardId}")
	public ApiResponse<BoardDetailResponse> detail(@PathVariable Long boardId) {
		return ApiResponse.success(boardService.detail(boardId));
	}

	@PutMapping("/update/{boardId}")
	public ApiResponse<BoardDetailResponse> update(
			@PathVariable Long boardId, @Valid @RequestBody BoardWriteRequest request) {
		return ApiResponse.success(boardService.update(boardId, request.title(), request.content()));
	}

	@DeleteMapping("/delete/{boardId}")
	public ResponseEntity<Void> delete(@PathVariable Long boardId) {
		boardService.delete(boardId);
		return ResponseEntity.noContent().build();
	}
}
