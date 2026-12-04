package com.grioteproject.platform.member.domain.port;

import java.time.Instant;

/** The trace of who wrote to which author and when: the messages themselves are not kept. */
public interface AuthorContactStore {

    void record(Long senderId, Long authorId, Instant at);

    long countBySenderSince(Long senderId, Instant since);

    long countBetweenSince(Long senderId, Long authorId, Instant since);
}
