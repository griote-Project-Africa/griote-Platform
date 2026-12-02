package com.grioteproject.platform.analytics.domain.model;

import java.time.Instant;

public record RequestFailure(Instant at, String path, String method, int statusCode, Integer responseMs,
                             String ip, String countryCode) {
}
