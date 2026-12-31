package com.pict.board.service;

import com.pict.board.domain.User;
import com.pict.board.domain.UserRole;
import com.pict.board.exception.BoardAccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class BoardPermissionService {

	public Access access(User requester, User author) {
		if (requester.getTeamId() != author.getTeamId()) {
			return Access.DENIED;
		}
		if (requester.getUserId().equals(author.getUserId()) || requester.getRole() == UserRole.LEADER) {
			return Access.EDIT;
		}
		return Access.READ;
	}

	public enum Access {
		EDIT, READ, DENIED;

		public void requireRead() {
			if (this == DENIED) {
				throw new BoardAccessDeniedException();
			}
		}

		public void requireEdit() {
			if (this != EDIT) {
				throw new BoardAccessDeniedException();
			}
		}
	}
}
