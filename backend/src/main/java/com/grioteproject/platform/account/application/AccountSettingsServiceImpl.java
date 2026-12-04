package com.grioteproject.platform.account.application;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.model.AccountDeleting;
import com.grioteproject.platform.account.domain.port.AccountEvents;
import com.grioteproject.platform.account.domain.port.AccountStore;
import com.grioteproject.platform.account.domain.port.PasswordHasher;
import com.grioteproject.platform.account.domain.port.RefreshTokenStore;
import com.grioteproject.platform.shared.exception.BadRequestException;
import com.grioteproject.platform.shared.exception.NotFoundException;
import com.grioteproject.platform.shared.util.PasswordPolicy;

import java.time.Instant;

public class AccountSettingsServiceImpl implements AccountSettingsService {
    private final AccountStore accounts;
    private final PasswordHasher passwords;
    private final RefreshTokenStore sessions;
    private final AccountEvents events;

    public AccountSettingsServiceImpl(AccountStore accounts, PasswordHasher passwords,
                                      RefreshTokenStore sessions, AccountEvents events) {
        this.accounts = accounts;
        this.passwords = passwords;
        this.sessions = sessions;
        this.events = events;
    }

    @Override
    public void changePassword(Long accountId, String oldPassword, String newPassword) {
        Account account = require(accountId);
        if (!passwords.matches(oldPassword, account.getPasswordHash())) {
            throw new BadRequestException("Ancien mot de passe incorrect.");
        }
        PasswordPolicy.require(newPassword);
        account.setPasswordHash(passwords.hash(newPassword));
        account.setUpdatedAt(Instant.now());
        accounts.save(account);
        sessions.revokeAll(accountId);
    }

    @Override
    public void rename(Long accountId, String firstName, String lastName) {
        Account account = require(accountId);
        if (firstName != null && !firstName.isBlank()) account.setFirstName(firstName.trim());
        if (lastName != null && !lastName.isBlank()) account.setLastName(lastName.trim());
        account.setUpdatedAt(Instant.now());
        accounts.save(account);
    }

    @Override
    public void deleteAccount(Long accountId) {
        require(accountId);
        events.deleting(new AccountDeleting(accountId));
        accounts.delete(accountId);
    }

    private Account require(Long accountId) {
        return accounts.findById(accountId).orElseThrow(() -> new NotFoundException("Utilisateur", "id", accountId));
    }
}
