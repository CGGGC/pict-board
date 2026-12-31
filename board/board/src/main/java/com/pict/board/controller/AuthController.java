package com.pict.board.controller;

import com.pict.board.dto.ApiResponse;
import com.pict.board.dto.TestLoginRequest;
import com.pict.board.dto.TokenResponse;
import com.pict.board.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "board.test-login.enabled", havingValue = "true")
public class AuthController {

	private final AuthService authService;

	@PostMapping("/test-login")
	public ResponseEntity<ApiResponse<TokenResponse>> login(@Valid @RequestBody TestLoginRequest request) {
		TokenResponse token = authService.login(request.teamId(), request.role());
		return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ApiResponse.success(token));
	}
}
