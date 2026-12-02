package com.grioteproject.platform.account.infra.security;

import com.grioteproject.platform.account.domain.port.LoginThrottle;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Failures kept in memory: one API instance serves the platform, and a restart forgiving everyone
 * is a fair price for not writing every wrong password to the database.
 */
@Component
class InMemoryLoginThrottle implements LoginThrottle {

    static final int MAX_FAILURES = 5;
    static final Duration WINDOW = Duration.ofMinutes(15);
    /** Guesses at random addresses must not grow the map without end. */
    private static final int PURGE_ABOVE = 10_000;

    private final Map<String, Deque<Instant>> failures = new ConcurrentHashMap<>();

    @Override
    public boolean blocked(String key, Instant now) {
        Deque<Instant> recent = failures.get(key);
        if (recent == null) return false;
        synchronized (recent) {
            forget(recent, now);
            return recent.size() >= MAX_FAILURES;
        }
    }

    @Override
    public void failed(String key, Instant now) {
        if (failures.size() > PURGE_ABOVE) purge(now);
        Deque<Instant> recent = failures.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (recent) {
            forget(recent, now);
            recent.addLast(now);
        }
    }

    @Override
    public void succeeded(String key) {
        failures.remove(key);
    }

    private static void forget(Deque<Instant> recent, Instant now) {
        Instant limit = now.minus(WINDOW);
        while (!recent.isEmpty() && recent.peekFirst().isBefore(limit)) recent.pollFirst();
    }

    private void purge(Instant now) {
        failures.entrySet().removeIf(entry -> {
            synchronized (entry.getValue()) {
                forget(entry.getValue(), now);
                return entry.getValue().isEmpty();
            }
        });
    }
}
