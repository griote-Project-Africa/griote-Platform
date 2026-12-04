package com.grioteproject.platform.account.infra.persistence;

import com.grioteproject.platform.account.application.AccountStatistics;
import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.model.Role;
import com.grioteproject.platform.account.domain.port.AccountStore;
import com.grioteproject.platform.shared.stats.TrendPeriod;
import com.grioteproject.platform.support.PostgresIT;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class JdbcAccountStatisticsIT extends PostgresIT {

    @Autowired
    private AccountStatistics statistics;
    @Autowired
    private AccountStore accounts;

    private void account(String email, Role role, boolean verified, String createdAt) {
        accounts.save(Account.builder().email(email).passwordHash("x").firstName("A").lastName("B").role(role)
                .emailVerified(verified).createdAt(Instant.parse(createdAt)).build());
    }

    @Test
    @DisplayName("accounts are counted in total, verified and per role, by PostgreSQL")
    void counts() {
        account("a@example.com", Role.USER, true, "2026-03-01T10:00:00Z");
        account("b@example.com", Role.USER, false, "2026-03-01T11:00:00Z");
        account("c@example.com", Role.ADMIN, true, "2026-03-02T10:00:00Z");

        assertThat(statistics.totalAccounts()).isEqualTo(3);
        assertThat(statistics.verifiedAccounts()).isEqualTo(2);
        assertThat(statistics.accountsByRole()).containsExactly(org.assertj.core.api.Assertions.entry("USER", 2L),
                org.assertj.core.api.Assertions.entry("ADMIN", 1L));
    }

    @Test
    @DisplayName("registrations are grouped by day, ISO week or month, oldest first, from the given instant")
    void trends() {
        account("a@example.com", Role.USER, true, "2026-02-27T23:30:00Z");
        account("b@example.com", Role.USER, true, "2026-03-02T10:00:00Z");
        account("c@example.com", Role.USER, true, "2026-03-02T12:00:00Z");
        account("d@example.com", Role.USER, true, "2026-03-09T12:00:00Z");
        Instant since = Instant.parse("2026-02-01T00:00:00Z");

        assertThat(statistics.registrationsSince(TrendPeriod.DAY, since)).containsExactly(
                org.assertj.core.api.Assertions.entry("2026-02-27", 1L),
                org.assertj.core.api.Assertions.entry("2026-03-02", 2L),
                org.assertj.core.api.Assertions.entry("2026-03-09", 1L));
        assertThat(statistics.registrationsSince(TrendPeriod.WEEK, since)).containsExactly(
                org.assertj.core.api.Assertions.entry("2026-09", 1L),
                org.assertj.core.api.Assertions.entry("2026-10", 2L),
                org.assertj.core.api.Assertions.entry("2026-11", 1L));
        assertThat(statistics.registrationsSince(TrendPeriod.MONTH, since)).containsExactly(
                org.assertj.core.api.Assertions.entry("2026-02", 1L),
                org.assertj.core.api.Assertions.entry("2026-03", 3L));
        assertThat(statistics.registrationsSince(TrendPeriod.MONTH, Instant.parse("2026-03-01T00:00:00Z")))
                .containsOnlyKeys("2026-03");
    }
}
