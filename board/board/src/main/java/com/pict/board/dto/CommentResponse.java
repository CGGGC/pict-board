package com.pict.board.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.pict.board.domain.BoardComment;
import com.pict.board.domain.UserRole;

import java.time.Instant;
import java.time.ZoneOffset;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CommentResponse(
		Long commentId, Long parentCommentId, int teamId, UserRole role, String content,
		Instant createdAt, Instant updatedAt, boolean deleted, boolean canEdit
) {
	public static CommentResponse from(BoardComment comment, Long requesterId) {
		var author = comment.getAuthor();
		boolean deleted = comment.isDeleted();
		return new CommentResponse(comment.getCommentId(), comment.getParentCommentId(), author.getTeamId(),
				author.getRole(), deleted ? null : comment.getContent(), comment.getCreatedAt().toInstant(ZoneOffset.UTC),
				comment.getUpdatedAt() == null ? null : comment.getUpdatedAt().toInstant(ZoneOffset.UTC),
				deleted, !deleted && author.getUserId().equals(requesterId));
	}
}
