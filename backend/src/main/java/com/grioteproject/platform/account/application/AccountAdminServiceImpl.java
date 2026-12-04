package com.grioteproject.platform.account.application;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.model.AccountDeleting;
import com.grioteproject.platform.account.domain.model.AccountSearch;
import com.grioteproject.platform.account.domain.model.Role;
import com.grioteproject.platform.account.domain.port.AccountEvents;
import com.grioteproject.platform.account.domain.port.AccountStore;
import com.grioteproject.platform.account.domain.port.PasswordHasher;
import com.grioteproject.platform.account.domain.port.RefreshTokenStore;
import com.grioteproject.platform.shared.exception.BadRequestException;
import com.grioteproject.platform.shared.exception.ConflictException;
import com.grioteproject.platform.shared.exception.ForbiddenException;
import com.grioteproject.platform.shared.exception.NotFoundException;
import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;
import com.grioteproject.platform.shared.util.PasswordPolicy;

import java.time.Instant;

public class AccountAdminServiceImpl implements AccountAdminService {
    private final AccountStore accounts;
    private final PasswordHasher passwords;
    private final RefreshTokenStore sessions;
    private final AccountEvents events;

    public AccountAdminServiceImpl(AccountStore accounts, PasswordHasher passwords,
                                   RefreshTokenStore sessions, AccountEvents events) {
        this.accounts = accounts;
        this.passwords = passwords;
        this.sessions = sessions;
        this.events = events;
    }

    @Override
    public Paged<AccountSummary> search(AccountSearch search, PageQuery page) {
        return accounts.search(search, page).map(AccountSummary::of);
    }

    @Override
    public AccountSummary find(Long id) {
        return AccountSummary.of(require(id));
    }

    @Override
    public AccountSummary createAdmin(NewAdmin admin) {
        PasswordPolicy.require(admin.password());
        String email = admin.email().trim().toLowerCase();
        if (accounts.findByEmail(email).isPresent()) {
            throw new ConflictException("Un compte existe déjà avec cette adresse email.");
        }
        return AccountSummary.of(accounts.save(Account.builder()
                .email(email)
                .passwordHash(passwords.hash(admin.password()))
                .firstName(admin.firstName().trim())
                .lastName(admin.lastName().trim())
                .role(Role.ADMIN)
                .emailVerified(true)
                .build()));
    }

    @Override
    public AccountSummary changeRole(Long actorId, Long id, Role role) {
        return update(actorId, id, new AccountChanges(null, null, null, role, null));
    }

    @Override
    public AccountSummary update(Long actorId, Long id, AccountChanges changes) {
        Account account = require(id);
        Role before = account.getRole();
        if (changes.firstName() != null && !changes.firstName().isBlank()) account.setFirstName(changes.firstName().trim());
        if (changes.lastName() != null && !changes.lastName().isBlank()) account.setLastName(changes.lastName().trim());
        if (changes.email() != null && !changes.email().isBlank()) changeEmail(account, changes.email().trim().toLowerCase());
        if (changes.emailVerified() != null) account.setEmailVerified(changes.emailVerified());
        if (changes.role() != null && changes.role() != before) {
            // An admin who demotes themselves can lock the back office with nobody left to undo it.
            if (actorId.equals(id)) throw new ForbiddenException("Vous ne pouvez pas modifier votre propre rôle.");
            account.setRole(changes.role());
        }
        account.setUpdatedAt(Instant.now());
        Account saved = accounts.save(account);
        // The role travels inside the access token: a changed one has to end the sessions that carry the old one.
        if (saved.getRole() != before) sessions.revokeAll(id);
        return AccountSummary.of(saved);
    }

    @Override
    public void delete(Long actorId, Long id) {
        if (actorId.equals(id)) throw new ForbiddenException("Vous ne pouvez pas supprimer votre propre compte ici.");
        require(id);
        events.deleting(new AccountDeleting(id));
        accounts.delete(id);
    }

    private void changeEmail(Account account, String email) {
        if (email.equalsIgnoreCase(account.getEmail())) return;
        if (accounts.findByEmail(email).isPresent()) throw new ConflictException("Cette adresse email est déjà utilisée.");
        if (!email.contains("@")) throw new BadRequestException("Adresse email invalide.");
        account.setEmail(email);
    }

    private Account require(Long id) {
        return accounts.findById(id).orElseThrow(() -> new NotFoundException("Utilisateur", "id", id));
    }
}
