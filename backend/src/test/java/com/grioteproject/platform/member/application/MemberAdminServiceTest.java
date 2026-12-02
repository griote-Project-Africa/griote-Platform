package com.grioteproject.platform.member.application;

import com.grioteproject.platform.account.application.AccountAdminService;
import com.grioteproject.platform.account.application.AccountAdminServiceImpl;
import com.grioteproject.platform.account.application.InMemoryAccountStore;
import com.grioteproject.platform.account.application.InMemoryRefreshTokenStore;
import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.model.AccountSearch;
import com.grioteproject.platform.account.domain.model.Role;
import com.grioteproject.platform.member.domain.model.MemberProfile;
import com.grioteproject.platform.member.domain.model.ProfileChanges;
import com.grioteproject.platform.shared.exception.BadRequestException;
import com.grioteproject.platform.shared.paging.PageQuery;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class MemberAdminServiceTest {

    private final InMemoryAccountStore accounts = new InMemoryAccountStore();
    private final InMemoryMemberProfileStore profiles = new InMemoryMemberProfileStore();
    private final AccountAdminService accountAdmin = new AccountAdminServiceImpl(accounts, mock(com.grioteproject.platform.account.domain.port.PasswordHasher.class),
            new InMemoryRefreshTokenStore(), mock(com.grioteproject.platform.account.domain.port.AccountEvents.class));
    private final MemberAdminService service = new MemberAdminServiceImpl(accountAdmin, profiles,
            Clock.fixed(Instant.parse("2026-06-01T10:00:00Z"), ZoneOffset.UTC));

    private Account account(String email, Role role) {
        return accounts.save(Account.builder().email(email).passwordHash("x").firstName("First").lastName("Last").role(role).build());
    }

    @Test
    @DisplayName("the list pairs each account with its profile, and gives an empty one to those without")
    void listsWithProfiles() {
        Account awa = account("awa@example.com", Role.USER);
        Account kofi = account("kofi@example.com", Role.USER);
        profiles.save(MemberProfile.builder().accountId(awa.getId()).country("Cameroun").build());

        var page = service.search(AccountSearch.none(), new PageQuery(0, 10));

        assertThat(page.total()).isEqualTo(2);
        assertThat(page.items()).extracting(view -> view.account().id()).containsExactly(kofi.getId(), awa.getId());
        assertThat(page.items().get(1).profile().getCountry()).isEqualTo("Cameroun");
        assertThat(page.items().get(0).profile().getCountry()).isNull();
    }

    @Test
    @DisplayName("an edit changes the account and the profile together")
    void editsBoth() {
        Account actor = account("boss@example.com", Role.ADMIN);
        Account member = account("awa@example.com", Role.USER);

        MemberView view = service.update(actor.getId(), member.getId(), new MemberChanges("Awa2", null, null, null, true,
                new ProfileChanges("Bio", null, null, null, null, "Mali")));

        assertThat(view.account().firstName()).isEqualTo("Awa2");
        assertThat(accounts.stored(member.getId()).isEmailVerified()).isTrue();
        assertThat(profiles.stored(member.getId()).getCountry()).isEqualTo("Mali");
    }

    @Test
    @DisplayName("a refused profile value leaves the account untouched too")
    void refusesAtomically() {
        Account actor = account("boss@example.com", Role.ADMIN);
        Account member = account("awa@example.com", Role.USER);

        assertThatThrownBy(() -> service.update(actor.getId(), member.getId(), new MemberChanges("Awa2", null, null, null, null,
                new ProfileChanges(null, null, "bad", null, null, null)))).isInstanceOf(BadRequestException.class);

        assertThat(accounts.stored(member.getId()).getFirstName()).isEqualTo("First");
    }

    @Test
    @DisplayName("a role change and a deletion go through the account rules")
    void delegatesToTheAccount() {
        Account actor = account("boss@example.com", Role.ADMIN);
        Account member = account("awa@example.com", Role.USER);

        assertThat(service.changeRole(actor.getId(), member.getId(), Role.ADMIN).account().role()).isEqualTo(Role.ADMIN);
        service.delete(actor.getId(), member.getId());

        assertThat(accounts.contains(member.getId())).isFalse();
    }
}
