package com.grioteproject.platform.member.infra.persistence;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.port.AccountStore;
import com.grioteproject.platform.member.domain.port.AuthorContactStore;
import com.grioteproject.platform.support.PostgresIT;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class JdbcAuthorContactStoreIT extends PostgresIT {

    private static final Instant NOW = Instant.parse("2026-06-01T10:00:00Z");

    @Autowired
    private AuthorContactStore contacts;
    @Autowired
    private AccountStore accounts;

    private Long account(String email) {
        return accounts.save(Account.builder().email(email).passwordHash("x").firstName("A").lastName("B").build()).getId();
    }

    @Test
    @DisplayName("messages are counted per sender, and per sender and author, from an instant")
    void counts() {
        Long paul = account("paul@example.com");
        Long awa = account("awa@example.com");
        Long bea = account("bea@example.com");
        contacts.record(paul, awa, NOW.minusSeconds(3 * 86400));
        contacts.record(paul, awa, NOW);
        contacts.record(paul, bea, NOW);
        contacts.record(awa, bea, NOW);

        Instant since = NOW.minusSeconds(86400);
        assertThat(contacts.countBySenderSince(paul, since)).isEqualTo(2);
        assertThat(contacts.countBetweenSince(paul, awa, since)).isEqualTo(1);
        assertThat(contacts.countBetweenSince(paul, awa, NOW.minusSeconds(4 * 86400))).isEqualTo(2);
        assertThat(contacts.countBetweenSince(bea, awa, since)).isZero();
    }
}
