package com.grioteproject.platform.content.application;

/** What the back office sees of a flagged comment. */
public record ReportedCommentView(CommentView comment, long reports, String lastReason) {
}
