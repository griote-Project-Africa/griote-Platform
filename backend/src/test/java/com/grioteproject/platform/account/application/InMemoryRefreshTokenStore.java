package com.grioteproject.platform.account.application;

import com.grioteproject.platform.account.domain.model.RefreshSession;
import com.grioteproject.platform.account.domain.port.RefreshTokenStore;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryRefreshTokenStore implements RefreshTokenStore {

    private final Map<String, RefreshSession> rows = new LinkedHashMap<>();

    public int size() {
        return rows.size();
    }

    public boolean has(String tokenHash) {
        return rows.containsKey(tokenHash);
    }

    public long countOf(Long accountId) {
        return rows.values().stream().filter(session -> session.accountId().equals(accountId)).count();
    }

    @Override
    public void save(RefreshSession session) {
        rows.put(session.tokenHash(), session);
    }

    @Override
    public Optional<Long> consume(String tokenHash, Instant now) {
        RefreshSession session = rows.remove(tokenHash);
        return Optional.ofNullable(session).filter(found -> found.expiresAt().isAfter(now)).map(RefreshSession::accountId);
    }

    @Override
    public void revoke(String tokenHash) {
        rows.remove(tokenHash);
    }

    @Override
    public void revokeAll(Long accountId) {
        rows.values().removeIf(session -> session.accountId().equals(accountId));
    }
}
