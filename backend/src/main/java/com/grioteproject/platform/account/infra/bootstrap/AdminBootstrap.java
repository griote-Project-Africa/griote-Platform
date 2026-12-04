package com.grioteproject.platform.account.infra.bootstrap;

import com.grioteproject.platform.account.application.AccountAdminService;
import com.grioteproject.platform.account.application.NewAdmin;
import com.grioteproject.platform.account.domain.model.AccountSearch;
import com.grioteproject.platform.account.domain.model.Role;
import com.grioteproject.platform.shared.paging.PageQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Creates the first admin of an empty back office from ADMIN_EMAIL / ADMIN_PASSWORD.
 *
 * Once any admin exists it does nothing, so a deployment that forgets the variables later does
 * not open a second account with a guessable password. With no admin and no password it refuses
 * to start rather than invent one.
 */
@Component
@Order(1)
@ConditionalOnProperty(name = "app.admin.bootstrap", havingValue = "true", matchIfMissing = true)
public class AdminBootstrap implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final AccountAdminService admins;
    private final String email;
    private final String password;

    public AdminBootstrap(AccountAdminService admins,
                          @Value("${app.admin.email:admin@griote.org}") String email,
                          @Value("${app.admin.bootstrap-password:}") String password) {
        this.admins = admins;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (admins.search(new AccountSearch(Role.ADMIN, null, null), new PageQuery(0, 1)).total() > 0) return;
        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "No admin exists yet and ADMIN_PASSWORD is not set: refusing to create one with a default password");
        }
        admins.createAdmin(new NewAdmin(email, password, "Admin", "Griote"));
        log.info("Bootstrapped the first admin '{}'", email);
    }
}
