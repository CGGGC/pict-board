package com.pict.board.exception;

import com.pict.board.dto.ApiResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Objects;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {
	@ExceptionHandler(BoardAccessDeniedException.class)
	@ResponseStatus(HttpStatus.FORBIDDEN)
	public ApiResponse<Void> handleBoardAccessDenied(BoardAccessDeniedException exception) {
		return ApiResponse.error(exception.getMessage());
	}

	@ExceptionHandler(UnauthenticatedException.class)
	public ResponseEntity<ApiResponse<Void>> handleUnauthenticated(UnauthenticatedException exception) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.header(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
				.body(ApiResponse.error(exception.getMessage()));
	}

	@ExceptionHandler(HandlerMethodValidationException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ApiResponse<Void> handleInvalidParameters() {
		return ApiResponse.error("검색어 또는 페이지 번호를 확인해 주세요.");
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ApiResponse<Void> handleInvalidParameterType(MethodArgumentTypeMismatchException exception) {
		return ApiResponse.error("'" + exception.getName() + "' 값의 형식을 확인해 주세요.");
	}

	@ExceptionHandler(BoardNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ApiResponse<Void> handleBoardNotFound(BoardNotFoundException exception) {
		return ApiResponse.error(exception.getMessage());
	}

	@ExceptionHandler(CommentNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ApiResponse<Void> handleCommentNotFound(CommentNotFoundException exception) {
		return ApiResponse.error(exception.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ApiResponse<Void> handleValidationFailure(MethodArgumentNotValidException exception) {
		String message = exception.getBindingResult().getAllErrors().stream()
				.map(ObjectError::getDefaultMessage)
				.filter(Objects::nonNull)
				.sorted()
				.collect(Collectors.joining(" "));
		return ApiResponse.error(message);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ApiResponse<Void> handleUnreadableBody() {
		return ApiResponse.error("요청 본문을 올바른 JSON 형식으로 보내 주세요.");
	}
}
