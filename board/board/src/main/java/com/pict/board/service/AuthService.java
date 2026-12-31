package com.pict.board.service;

import com.pict.board.domain.User;
import com.pict.board.domain.UserRole;
import com.pict.board.dto.TokenResponse;
import com.pict.board.exception.BoardAccessDeniedException;
import com.pict.board.exception.UnauthenticatedException;
import com.pict.board.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
@RequiredArgsConstructor
public class AuthService {

	private static final Duration TOKEN_LIFETIME = Duration.ofHours(1);

	private final UserRepository userRepository;
	private final Clock clock;
	private final SecureRandom random = new SecureRandom();
	private final ConcurrentMap<String, Session> sessions = new ConcurrentHashMap<>();

	public TokenResponse login(int teamId, UserRole role) {
		User user = userRepository.findByTeamIdAndRoleAndUserIdBetween(teamId, role, 1, 4)
				.orElseThrow(BoardAccessDeniedException::new);
		Instant now = clock.instant();
		sessions.values().removeIf(session -> !session.expiresAt().isAfter(now));

		byte[] tokenBytes = new byte[32];
		random.nextBytes(tokenBytes);
		String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
		Instant expiresAt = now.plus(TOKEN_LIFETIME);
		sessions.put(token, new Session(user.getUserId(), expiresAt));
		return new TokenResponse(token, expiresAt, user.getUserId());
	}

	public Long authenticate(String token) {
		Session session = sessions.get(token);
		if (session == null) {
			throw new UnauthenticatedException();
		}
		if (!session.expiresAt().isAfter(clock.instant())) {
			sessions.remove(token, session);
			throw new UnauthenticatedException();
		}
		return session.userId();
	}

	private record Session(Long userId, Instant expiresAt) {
	}
}
