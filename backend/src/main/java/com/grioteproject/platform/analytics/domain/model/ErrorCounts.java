package com.grioteproject.platform.analytics.domain.model;

/** {@code serverErrors}: status 500 and up. {@code failures}: status 400 and up. */
public record ErrorCounts(long serverErrors, long failures, long requests) {
}
