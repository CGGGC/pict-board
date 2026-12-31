package com.pict.board.dto;

import com.pict.board.domain.UserRole;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record TestLoginRequest(
		@NotNull @Min(1) @Max(2) Integer teamId,
		@NotNull UserRole role
) {
}
