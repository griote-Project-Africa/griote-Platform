package com.grioteproject.platform.content.application;

import com.grioteproject.platform.account.application.AccountSummary;
import com.grioteproject.platform.content.domain.model.Comment;

/** A comment with the person who wrote it; null when that account is gone. */
public record CommentView(Comment comment, AccountSummary author) {
}
