package com.grioteproject.platform.account.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AccountTest {

    @Test
    @DisplayName("a member recognised as an author becomes one, and the change is reported")
    void aMemberBecomesAnAuthor() {
        Account member = Account.builder().role(Role.USER).build();

        assertThat(member.recogniseAsAuthor()).isTrue();
        assertThat(member.getRole()).isEqualTo(Role.AUTHOR);
    }

    @Test
    @DisplayName("an author or an admin recognised again keeps their role: nothing is ever taken away")
    void recognitionNeverDemotes() {
        Account author = Account.builder().role(Role.AUTHOR).build();
        Account admin = Account.builder().role(Role.ADMIN).build();

        assertThat(author.recogniseAsAuthor()).isFalse();
        assertThat(admin.recogniseAsAuthor()).isFalse();
        assertThat(author.getRole()).isEqualTo(Role.AUTHOR);
        assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
    }
}
