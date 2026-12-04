package com.grioteproject.platform.analytics.application;

/** {@code errorRate}: percent of requests that failed (status 400 and up), two decimals. */
public record ErrorSummary(long errors, long httpErrors, long totalRequests, double errorRate) {
}
