package com.grioteproject.platform.content.domain.model;

/** A comment some readers flagged, with how many did and the reason of the latest report. */
public record ReportedComment(Comment comment, long reports, String lastReason) {
}
