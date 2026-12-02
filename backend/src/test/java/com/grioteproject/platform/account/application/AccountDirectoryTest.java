package com.grioteproject.platform.account.application;

import com.grioteproject.platform.account.domain.model.Account;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AccountDirectoryTest {

    private final InMemoryAccountStore accounts = new InMemoryAccountStore();
    private final AccountDirectory directory = new AccountDirectoryImpl(accounts);

    @Test
    @DisplayName("other modules get accounts by id, and unknown ids are simply absent")
    void looksUpByIds() {
        Account awa = accounts.save(Account.builder().email("awa@example.com").passwordHash("x").firstName("Awa").lastName("D").build());

        assertThat(directory.find(awa.getId())).get().extracting(AccountSummary::firstName).isEqualTo("Awa");
        assertThat(directory.find(999L)).isEmpty();
        assertThat(directory.findAll(List.of(awa.getId(), 999L))).containsOnlyKeys(awa.getId());
    }
}
