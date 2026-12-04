package com.grioteproject.platform.account.infra.bootstrap;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.model.Role;
import com.grioteproject.platform.account.domain.port.AccountEvents;
import com.grioteproject.platform.account.domain.port.AccountStore;
import com.grioteproject.platform.account.domain.port.PasswordHasher;
import com.grioteproject.platform.support.PostgresIT;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class DemoAccountsSeederIT extends PostgresIT {

    @Autowired
    private AccountStore accounts;
    @Autowired
    private PasswordHasher hasher;
    @Autowired
    private AccountEvents events;
    @Autowired
    private PlatformTransactionManager transactions;
    @Autowired
    private JdbcClient jdbc;

    @Test
    @DisplayName("the two demo members are created verified, with their profile, and a second run changes nothing")
    void seeds() {
        DemoAccountsSeeder seeder = new DemoAccountsSeeder(accounts, hasher, events, new TransactionTemplate(transactions));

        seeder.run();
        seeder.run();

        for (String email : DemoAccountsSeeder.EMAILS) {
            Account account = accounts.findByEmail(email).orElseThrow();
            assertThat(account.getRole()).isEqualTo(Role.USER);
            assertThat(account.isEmailVerified()).isTrue();
            assertThat(hasher.matches(DemoAccountsSeeder.PASSWORD, account.getPasswordHash())).isTrue();
        }
        assertThat(jdbc.sql("SELECT count(*) FROM accounts").query(Long.class).single()).isEqualTo(2);
        assertThat(jdbc.sql("SELECT count(*) FROM member_profiles").query(Long.class).single()).isEqualTo(2);
    }

    @Test
    @DisplayName("an account that already uses a demo address is left alone")
    void keepsExisting() {
        accounts.save(Account.builder().email("USER1@griote.com").passwordHash("kept").firstName("Real").lastName("Person").build());
        DemoAccountsSeeder seeder = new DemoAccountsSeeder(accounts, hasher, events, new TransactionTemplate(transactions));

        seeder.run();

        assertThat(accounts.findByEmail("user1@griote.com").orElseThrow().getFirstName()).isEqualTo("Real");
        assertThat(jdbc.sql("SELECT count(*) FROM accounts").query(Long.class).single()).isEqualTo(2);
    }
}
