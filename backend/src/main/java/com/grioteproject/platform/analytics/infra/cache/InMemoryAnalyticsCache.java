package com.grioteproject.platform.analytics.infra.cache;

import com.grioteproject.platform.analytics.domain.port.AnalyticsCache;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

/**
 * Figures kept in this process only, so they vanish on restart and are never shared: the events
 * table stays the single source, and a miss just computes again. Two requests that miss together
 * may both compute; the cost of that is one extra aggregate, which beats locking every reader.
 */
@Component
class InMemoryAnalyticsCache implements AnalyticsCache {

    private record Entry(Object value, Instant expiresAt) {
    }

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();
    private final AtomicLong hits = new AtomicLong();
    private final AtomicLong misses = new AtomicLong();
    private final Clock clock;

    InMemoryAnalyticsCache(Clock clock) {
        this.clock = clock;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T remember(String key, Duration timeToLive, Supplier<T> compute) {
        Instant now = clock.instant();
        Entry entry = entries.get(key);
        if (entry != null && entry.expiresAt().isAfter(now)) {
            hits.incrementAndGet();
            return (T) entry.value();
        }
        misses.incrementAndGet();
        T value = compute.get();
        entries.put(key, new Entry(value, now.plus(timeToLive)));
        return value;
    }

    @Override
    public void flush(String key) {
        if (key == null) entries.clear();
        else entries.remove(key);
    }

    @Override
    public Figures figures() {
        Instant now = clock.instant();
        entries.values().removeIf(entry -> !entry.expiresAt().isAfter(now));
        return new Figures(hits.get(), misses.get(), entries.size(), entries.keySet().stream().mapToLong(String::length).sum());
    }
}
