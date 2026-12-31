package com.pict.board.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "`user`")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class User {

	@Id
	@Column(name = "user_id")
	private Long userId;

	@Column(name = "team_id", nullable = false)
	private int teamId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 6)
	private UserRole role;
}
