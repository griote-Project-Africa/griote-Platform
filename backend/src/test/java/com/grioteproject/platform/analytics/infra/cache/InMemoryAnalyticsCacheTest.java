package com.grioteproject.platform.analytics.infra.cache;

import com.grioteproject.platform.analytics.domain.port.AnalyticsCache;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryAnalyticsCacheTest {

    /** A clock the test moves by hand. */
    private static final class Ticking extends Clock {
        Instant now = Instant.parse("2026-06-01T10:00:00Z");

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    private final Ticking clock = new Ticking();
    private final InMemoryAnalyticsCache cache = new InMemoryAnalyticsCache(clock);
    private final AtomicInteger computed = new AtomicInteger();

    private int value(String key, Duration ttl) {
        return cache.remember(key, ttl, computed::incrementAndGet);
    }

    @Test
    @DisplayName("a figure is computed once while it is fresh, and again once its lifetime has passed")
    void remembersUntilExpiry() {
        assertThat(value("a", Duration.ofSeconds(30))).isEqualTo(1);
        assertThat(value("a", Duration.ofSeconds(30))).isEqualTo(1);

        clock.now = clock.now.plusSeconds(29);
        assertThat(value("a", Duration.ofSeconds(30))).isEqualTo(1);

        clock.now = clock.now.plusSeconds(1);
        assertThat(value("a", Duration.ofSeconds(30))).isEqualTo(2);
    }

    @Test
    @DisplayName("keys are independent")
    void independentKeys() {
        assertThat(value("a", Duration.ofMinutes(1))).isEqualTo(1);
        assertThat(value("b", Duration.ofMinutes(1))).isEqualTo(2);
        assertThat(value("a", Duration.ofMinutes(1))).isEqualTo(1);
    }

    @Test
    @DisplayName("flushing one key forgets that figure only; a null key forgets all of them")
    void flush() {
        value("a", Duration.ofMinutes(1));
        value("b", Duration.ofMinutes(1));

        cache.flush("a");
        assertThat(value("a", Duration.ofMinutes(1))).isEqualTo(3);
        assertThat(value("b", Duration.ofMinutes(1))).isEqualTo(2);

        cache.flush(null);
        assertThat(cache.figures().keys()).isZero();
        assertThat(value("b", Duration.ofMinutes(1))).isEqualTo(4);
    }

    @Test
    @DisplayName("the figures count hits, misses and live keys, and drop what has expired")
    void figures() {
        value("a", Duration.ofSeconds(10));
        value("a", Duration.ofSeconds(10));
        value("bb", Duration.ofMinutes(10));

        AnalyticsCache.Figures fresh = cache.figures();
        assertThat(fresh.hits()).isEqualTo(1);
        assertThat(fresh.misses()).isEqualTo(2);
        assertThat(fresh.keys()).isEqualTo(2);
        assertThat(fresh.keyCharacters()).isEqualTo(3);

        clock.now = clock.now.plusSeconds(11);
        assertThat(cache.figures().keys()).isEqualTo(1);
    }
}
