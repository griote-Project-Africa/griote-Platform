package com.grioteproject.platform.analytics.domain.port;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * Remembers a computed figure for a short time. Nothing here is ever the source of truth: after a
 * restart or a flush the report simply computes again from the events.
 */
public interface AnalyticsCache {

    <T> T remember(String key, Duration timeToLive, Supplier<T> compute);

    /** Forgets one figure, or every figure when the key is null. */
    void flush(String key);

    Figures figures();

    record Figures(long hits, long misses, int keys, long keyCharacters) {
    }
}
