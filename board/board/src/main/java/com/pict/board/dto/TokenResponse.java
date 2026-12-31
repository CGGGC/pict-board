package com.pict.board.dto;

import java.time.Instant;

public record TokenResponse(String accessToken, Instant expiresAt, Long userId) {
}
