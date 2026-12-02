package com.grioteproject.platform.analytics.application;

import com.grioteproject.platform.analytics.domain.port.AnalyticsCache;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** A cache that never expires, to prove what the service asks it to remember and for how long. */
final class MapCache implements AnalyticsCache {

    final Map<String, Object> values = new HashMap<>();
    final Map<String, Duration> lifetimes = new HashMap<>();
    long hits;
    long misses;
    String flushed = "never";

    @Override
    @SuppressWarnings("unchecked")
    public <T> T remember(String key, Duration timeToLive, Supplier<T> compute) {
        if (values.containsKey(key)) {
            hits++;
            return (T) values.get(key);
        }
        misses++;
        T value = compute.get();
        values.put(key, value);
        lifetimes.put(key, timeToLive);
        return value;
    }

    @Override
    public void flush(String key) {
        flushed = key == null ? "all" : key;
        if (key == null) values.clear();
        else values.remove(key);
    }

    @Override
    public Figures figures() {
        return new Figures(hits, misses, values.size(), 0);
    }
}
