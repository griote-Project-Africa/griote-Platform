package com.grioteproject.platform.member.infra.persistence;

import com.grioteproject.platform.member.domain.port.AuthorContactStore;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.time.Instant;

import static com.grioteproject.platform.shared.persistence.JdbcValues.at;

@Component
class JdbcAuthorContactStore implements AuthorContactStore {

    private final JdbcClient jdbc;

    JdbcAuthorContactStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void record(Long senderId, Long authorId, Instant at) {
        jdbc.sql("INSERT INTO author_contacts (sender_id, author_id, created_at) VALUES (:sender, :author, :at)")
                .param("sender", senderId).param("author", authorId).param("at", at(at)).update();
    }

    @Override
    public long countBySenderSince(Long senderId, Instant since) {
        return jdbc.sql("SELECT count(*) FROM author_contacts WHERE sender_id = :sender AND created_at >= :since")
                .param("sender", senderId).param("since", at(since)).query(Long.class).single();
    }

    @Override
    public long countBetweenSince(Long senderId, Long authorId, Instant since) {
        return jdbc.sql("""
                        SELECT count(*) FROM author_contacts
                        WHERE sender_id = :sender AND author_id = :author AND created_at >= :since""")
                .param("sender", senderId).param("author", authorId).param("since", at(since)).query(Long.class).single();
    }
}
