package com.grioteproject.platform.analytics.domain.model;

import java.time.Instant;

/** Response-time percentiles of the API requests of one hour, in milliseconds. */
public record HourLatency(Instant hour, double p50, double p95, double p99, long requests) {
}
