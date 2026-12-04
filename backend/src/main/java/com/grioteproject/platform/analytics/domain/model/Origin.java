package com.grioteproject.platform.analytics.domain.model;

/** Where a request came from: all optional, none of it is ever required to record an event. */
public record Origin(String ip, String countryCode, String userAgent) {

    public static Origin unknown() {
        return new Origin(null, null, null);
    }
}
