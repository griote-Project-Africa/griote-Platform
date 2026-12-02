package com.grioteproject.platform.account.infra.bootstrap;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.model.AccountRegistered;
import com.grioteproject.platform.account.domain.model.ProfileSeed;
import com.grioteproject.platform.account.domain.port.AccountEvents;
import com.grioteproject.platform.account.domain.port.AccountStore;
import com.grioteproject.platform.account.domain.port.PasswordHasher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

/**
 * Two verified members to sign in with on a development machine. Never in production, whatever the
 * property says: the password is public, written right here.
 */
@Component
@Order(2)
@Profile("!prod")
@ConditionalOnProperty(name = "app.seed-demo-users", havingValue = "true")
public class DemoAccountsSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoAccountsSeeder.class);

    static final String PASSWORD = "Griote2024!";
    static final List<String> EMAILS = List.of("user1@griote.com", "user2@griote.com");

    private final AccountStore accounts;
    private final PasswordHasher hasher;
    private final AccountEvents events;
    private final TransactionTemplate transaction;

    public DemoAccountsSeeder(AccountStore accounts, PasswordHasher hasher, AccountEvents events, TransactionTemplate transaction) {
        this.accounts = accounts;
        this.hasher = hasher;
        this.events = events;
        this.transaction = transaction;
    }

    @Override
    public void run(String... args) {
        for (int index = 0; index < EMAILS.size(); index++) {
            String email = EMAILS.get(index);
            int number = index + 1;
            if (accounts.findByEmail(email).isPresent()) continue;
            transaction.executeWithoutResult(status -> {
                Account saved = accounts.save(Account.builder().email(email).passwordHash(hasher.hash(PASSWORD))
                        .firstName("user" + number).lastName("name" + number).emailVerified(true).build());
                events.registered(new AccountRegistered(saved.getId(), ProfileSeed.empty()));
            });
            log.info("Seeded the demo member '{}'", email);
        }
    }
}
