package com.grioteproject.platform.account.application;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.model.Role;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AuthorRecognitionTest {

    private final InMemoryAccountStore accounts = new InMemoryAccountStore();
    private final AuthorRecognition recognition = new AuthorRecognitionImpl(accounts);

    private Account account(String email, Role role) {
        return accounts.save(Account.builder().email(email).passwordHash("x").firstName("Awa").lastName("D").role(role).build());
    }

    @Test
    @DisplayName("recognising a member stores the author role")
    void aMemberBecomesAnAuthor() {
        Account member = account("member@example.com", Role.USER);

        assertThat(recognition.recognise(member.getId())).isTrue();
        assertThat(accounts.findById(member.getId()).orElseThrow().getRole()).isEqualTo(Role.AUTHOR);
    }

    @Test
    @DisplayName("recognising again, an author or an admin changes nothing and reports it")
    void recognitionIsIdempotentAndNeverDemotes() {
        Account author = account("author@example.com", Role.AUTHOR);
        Account admin = account("admin@example.com", Role.ADMIN);

        assertThat(recognition.recognise(author.getId())).isFalse();
        assertThat(recognition.recognise(admin.getId())).isFalse();
        assertThat(accounts.findById(admin.getId()).orElseThrow().getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    @DisplayName("an account that no longer exists is ignored rather than failing the review that asked")
    void anUnknownAccountIsIgnored() {
        assertThat(recognition.recognise(404L)).isFalse();
    }
}
