package com.grioteproject.platform.account.domain.port;

import com.grioteproject.platform.account.domain.model.RefreshSession;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenStore {

    void save(RefreshSession session);

    /**
     * Removes the session and returns whose it was, in one statement: a refresh token works once,
     * so a copied cookie cannot be replayed after the real browser has rotated it.
     * Expired sessions are never returned.
     */
    Optional<Long> consume(String tokenHash, Instant now);

    void revoke(String tokenHash);

    /** Signs the account out everywhere: after a password change, a reset or a role change. */
    void revokeAll(Long accountId);
}
