package com.grioteproject.platform.account.application;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.model.AccountSearch;
import com.grioteproject.platform.account.domain.model.RefreshSession;
import com.grioteproject.platform.account.domain.model.Role;
import com.grioteproject.platform.shared.exception.ConflictException;
import com.grioteproject.platform.shared.exception.ForbiddenException;
import com.grioteproject.platform.shared.exception.NotFoundException;
import com.grioteproject.platform.shared.paging.PageQuery;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountAdminServiceTest {

    private final InMemoryAccountStore accounts = new InMemoryAccountStore();
    private final InMemoryRefreshTokenStore sessions = new InMemoryRefreshTokenStore();
    private final Fakes.RecordingEvents events = new Fakes.RecordingEvents();
    private final AccountAdminService admin =
            new AccountAdminServiceImpl(accounts, new Fakes.PlainHasher(), sessions, events);

    private Account account(String email, Role role) {
        return accounts.save(Account.builder().email(email).passwordHash("x").firstName("First").lastName("Last").role(role).build());
    }

    @Test
    @DisplayName("an admin is created verified, with the ADMIN role")
    void createsAnAdmin() {
        AccountSummary created = admin.createAdmin(new NewAdmin("Boss@Example.com", "Passw0rd!x", "Boss", "Man"));

        assertThat(created.role()).isEqualTo(Role.ADMIN);
        assertThat(accounts.stored(created.id()).isEmailVerified()).isTrue();
        assertThat(accounts.stored(created.id()).getEmail()).isEqualTo("boss@example.com");
    }

    @Test
    @DisplayName("an admin cannot take an address that is already used")
    void refusesADuplicateAdmin() {
        account("boss@example.com", Role.USER);

        assertThatThrownBy(() -> admin.createAdmin(new NewAdmin("boss@example.com", "Passw0rd!x", "A", "B")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    @DisplayName("changing a role signs the account out, because the role is inside its access token")
    void roleChangeEndsSessions() {
        Account actor = account("boss@example.com", Role.ADMIN);
        Account member = account("awa@example.com", Role.USER);
        sessions.save(new RefreshSession(member.getId(), "hash", Instant.now().plusSeconds(60)));

        AccountSummary updated = admin.changeRole(actor.getId(), member.getId(), Role.ADMIN);

        assertThat(updated.role()).isEqualTo(Role.ADMIN);
        assertThat(accounts.stored(member.getId()).getRole()).isEqualTo(Role.ADMIN);
        assertThat(sessions.countOf(member.getId())).isZero();
    }

    @Test
    @DisplayName("an admin cannot change their own role or delete their own account")
    void protectsTheActor() {
        Account actor = account("boss@example.com", Role.ADMIN);

        assertThatThrownBy(() -> admin.changeRole(actor.getId(), actor.getId(), Role.USER)).isInstanceOf(ForbiddenException.class);
        assertThatThrownBy(() -> admin.delete(actor.getId(), actor.getId())).isInstanceOf(ForbiddenException.class);
        assertThat(accounts.stored(actor.getId()).getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    @DisplayName("an update changes only what it names and refuses an address someone else holds")
    void updatesPartially() {
        Account actor = account("boss@example.com", Role.ADMIN);
        Account member = account("awa@example.com", Role.USER);
        account("taken@example.com", Role.USER);

        AccountSummary updated = admin.update(actor.getId(), member.getId(),
                new AccountChanges("Awa2", null, null, null, true));

        assertThat(updated.firstName()).isEqualTo("Awa2");
        assertThat(updated.lastName()).isEqualTo("Last");
        assertThat(accounts.stored(member.getId()).isEmailVerified()).isTrue();
        assertThatThrownBy(() -> admin.update(actor.getId(), member.getId(),
                new AccountChanges(null, null, "Taken@example.com", null, null))).isInstanceOf(ConflictException.class);
    }

    @Test
    @DisplayName("deleting another account publishes the event before removing it")
    void deletesAnother() {
        Account actor = account("boss@example.com", Role.ADMIN);
        Account member = account("awa@example.com", Role.USER);

        admin.delete(actor.getId(), member.getId());

        assertThat(events.deleting).extracting("accountId").containsExactly(member.getId());
        assertThat(accounts.contains(member.getId())).isFalse();
        assertThatThrownBy(() -> admin.find(member.getId())).isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("the list filters by role, email and name, newest first")
    void searches() {
        account("awa@example.com", Role.USER);
        account("boss@example.com", Role.ADMIN);
        account("kofi@example.com", Role.USER);

        assertThat(admin.search(new AccountSearch(Role.USER, null, null), new PageQuery(0, 10)).items())
                .extracting(AccountSummary::email).containsExactly("kofi@example.com", "awa@example.com");
        assertThat(admin.search(new AccountSearch(null, "BOSS", null), new PageQuery(0, 10)).total()).isEqualTo(1);
        assertThat(admin.search(AccountSearch.none(), new PageQuery(0, 2)).items()).hasSize(2);
    }
}
