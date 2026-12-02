package com.grioteproject.platform.account.application;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.model.RefreshSession;
import com.grioteproject.platform.shared.exception.BadRequestException;
import com.grioteproject.platform.shared.exception.NotFoundException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountSettingsServiceTest {

    private final InMemoryAccountStore accounts = new InMemoryAccountStore();
    private final InMemoryRefreshTokenStore sessions = new InMemoryRefreshTokenStore();
    private final Fakes.RecordingEvents events = new Fakes.RecordingEvents();
    private final AccountSettingsService settings =
            new AccountSettingsServiceImpl(accounts, new Fakes.PlainHasher(), sessions, events);

    private Account member() {
        Account account = accounts.save(Account.builder().email("awa@example.com").passwordHash("hashed:Old1pass!")
                .firstName("Awa").lastName("D").emailVerified(true).build());
        sessions.save(new RefreshSession(account.getId(), "hash", Instant.now().plusSeconds(60)));
        return account;
    }

    @Test
    @DisplayName("changing the password needs the current one and ends every session")
    void changesThePassword() {
        Account account = member();

        settings.changePassword(account.getId(), "Old1pass!", "New1pass!x");

        assertThat(accounts.stored(account.getId()).getPasswordHash()).isEqualTo("hashed:New1pass!x");
        assertThat(sessions.countOf(account.getId())).isZero();
    }

    @Test
    @DisplayName("a wrong current password or a weak new one changes nothing")
    void refusesBadInput() {
        Account account = member();

        assertThatThrownBy(() -> settings.changePassword(account.getId(), "wrong", "New1pass!x"))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> settings.changePassword(account.getId(), "Old1pass!", "weak"))
                .isInstanceOf(BadRequestException.class);

        assertThat(accounts.stored(account.getId()).getPasswordHash()).isEqualTo("hashed:Old1pass!");
        assertThat(sessions.countOf(account.getId())).isEqualTo(1);
    }

    @Test
    @DisplayName("deleting an account tells the other modules first, then removes it")
    void deletes() {
        Account account = member();

        settings.deleteAccount(account.getId());

        assertThat(events.deleting).extracting("accountId").containsExactly(account.getId());
        assertThat(accounts.contains(account.getId())).isFalse();
    }

    @Test
    @DisplayName("an unknown account is not found")
    void unknownAccount() {
        assertThatThrownBy(() -> settings.deleteAccount(99L)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> settings.changePassword(99L, "a", "b")).isInstanceOf(NotFoundException.class);
    }
}
