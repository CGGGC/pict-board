package com.pict.board.repository;

import com.pict.board.domain.User;
import com.pict.board.domain.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
	Optional<User> findByTeamIdAndRoleAndUserIdBetween(int teamId, UserRole role, long firstId, long lastId);
}
