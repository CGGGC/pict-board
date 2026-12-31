package com.pict.board.config;

import com.pict.board.dto.ApiResponse;
import com.pict.board.exception.UnauthenticatedException;
import com.pict.board.service.AuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static com.pict.board.config.SecurityConfig.AUTHENTICATED_USER_ID;

@RequiredArgsConstructor
class BoardAuthenticationFilter extends HttpFilter {

	private static final String BEARER_PREFIX = "Bearer ";

	private final AuthService authService;
	private final JsonMapper jsonMapper;

	@Override
	protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
		try {
			String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
			if (authorization == null || !authorization.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
				throw new UnauthenticatedException();
			}
			Long userId = authService.authenticate(authorization.substring(BEARER_PREFIX.length()));
			request.setAttribute(AUTHENTICATED_USER_ID, userId);
		} catch (UnauthenticatedException exception) {
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);
			response.setCharacterEncoding(StandardCharsets.UTF_8.name());
			jsonMapper.writeValue(response.getWriter(), ApiResponse.error(exception.getMessage()));
			return;
		}
		chain.doFilter(request, response);
	}
}
