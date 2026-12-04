package com.grioteproject.platform.account.domain.model;

import java.time.Instant;

/** One signed-in browser: the hash of its refresh token and when it stops working. */
public record RefreshSession(Long accountId, String tokenHash, Instant expiresAt) {
}
