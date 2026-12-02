package com.grioteproject.platform.account.infra.bootstrap;

import com.grioteproject.platform.account.application.AccountAdminService;
import com.grioteproject.platform.account.application.AccountSummary;
import com.grioteproject.platform.account.application.NewAdmin;
import com.grioteproject.platform.account.domain.model.Role;
import com.grioteproject.platform.shared.paging.Paged;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminBootstrapTest {

    private final AccountAdminService admins = mock(AccountAdminService.class);

    private void adminsExist(boolean exist) {
        AccountSummary admin = new AccountSummary(1L, "a@b.c", "A", "B", Role.ADMIN, true, Instant.now(), Instant.now());
        when(admins.search(any(), any())).thenReturn(new Paged<>(exist ? List.of(admin) : List.of(), 0, 1, exist ? 1 : 0));
    }

    @Test
    @DisplayName("an empty back office gets its first admin from the configured email and password")
    void createsTheFirstAdmin() {
        adminsExist(false);

        new AdminBootstrap(admins, "boss@griote.org", "Str0ng!pass").run();

        verify(admins).createAdmin(new NewAdmin("boss@griote.org", "Str0ng!pass", "Admin", "Griote"));
    }

    @Test
    @DisplayName("once an admin exists nothing is created, even with a password configured")
    void leavesAnExistingBackOfficeAlone() {
        adminsExist(true);

        new AdminBootstrap(admins, "boss@griote.org", "Str0ng!pass").run();

        verify(admins, never()).createAdmin(any());
    }

    @Test
    @DisplayName("with no admin and no password it refuses to start instead of inventing one")
    void refusesWithoutAPassword() {
        adminsExist(false);

        assertThatThrownBy(() -> new AdminBootstrap(admins, "boss@griote.org", " ").run())
                .isInstanceOf(IllegalStateException.class);
        verify(admins, never()).createAdmin(any());
    }
}
