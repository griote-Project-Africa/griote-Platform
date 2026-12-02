package com.grioteproject.platform.account.application;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.model.OneTimeTokens;
import com.grioteproject.platform.account.domain.model.RefreshSession;
import com.grioteproject.platform.mail.domain.Mailer;
import com.grioteproject.platform.mail.domain.PasswordResetEmail;
import com.grioteproject.platform.shared.exception.BadRequestException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class PasswordResetServiceTest {

    private final InMemoryAccountStore accounts = new InMemoryAccountStore();
    private final InMemoryAccountTokenStore tokens = new InMemoryAccountTokenStore();
    private final InMemoryRefreshTokenStore sessions = new InMemoryRefreshTokenStore();
    private final Mailer mail = mock(Mailer.class);
    private final PasswordResetService reset = new PasswordResetServiceImpl(accounts, tokens, sessions,
            new OneTimeTokens(), new Fakes.PlainHasher(), mail);

    private Account member() {
        return accounts.save(Account.builder().email("awa@example.com").passwordHash("hashed:Old1pass!").firstName("Awa").lastName("D").build());
    }

    private String sentToken() {
        ArgumentCaptor<PasswordResetEmail> sent = ArgumentCaptor.forClass(PasswordResetEmail.class);
        verify(mail).send(sent.capture());
        return sent.getValue().token();
    }

    @Test
    @DisplayName("the emailed link sets a new password, once, and signs every session out")
    void resetsThePassword() {
        Account account = member();
        sessions.save(new RefreshSession(account.getId(), "hash", Instant.now().plusSeconds(60)));
        reset.request("awa@example.com");
        String token = sentToken();

        reset.reset(token, "New1pass!x");

        assertThat(accounts.stored(account.getId()).getPasswordHash()).isEqualTo("hashed:New1pass!x");
        assertThat(sessions.countOf(account.getId())).isZero();
        assertThatThrownBy(() -> reset.reset(token, "Other1pass!")).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("a weak new password is refused and the link stays usable")
    void refusesAWeakPassword() {
        Account account = member();
        reset.request("awa@example.com");
        String token = sentToken();

        assertThatThrownBy(() -> reset.reset(token, "weak")).isInstanceOf(BadRequestException.class);

        assertThat(accounts.stored(account.getId()).getPasswordHash()).isEqualTo("hashed:Old1pass!");
        reset.reset(token, "New1pass!x");
    }

    @Test
    @DisplayName("asking for a reset with an unknown address sends nothing and reveals nothing")
    void unknownAddressIsSilent() {
        reset.request("nobody@example.com");

        verify(mail, never()).send(any());
    }

    @Test
    @DisplayName("an unknown link is refused")
    void refusesAnUnknownLink() {
        assertThatThrownBy(() -> reset.reset("nope", "New1pass!x")).isInstanceOf(BadRequestException.class);
    }
}
