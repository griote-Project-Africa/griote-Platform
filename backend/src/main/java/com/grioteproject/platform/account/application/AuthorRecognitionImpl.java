package com.grioteproject.platform.account.application;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.port.AccountStore;

import java.time.Instant;

public class AuthorRecognitionImpl implements AuthorRecognition {
    private final AccountStore accounts;

    public AuthorRecognitionImpl(AccountStore accounts) {
        this.accounts = accounts;
    }

    @Override
    public boolean recognise(Long accountId) {
        Account account = accounts.findById(accountId).orElse(null);
        if (account == null || !account.recogniseAsAuthor()) return false;
        account.setUpdatedAt(Instant.now());
        // The role is read from the access token only to open routes, and AUTHOR opens none that USER does not:
        // the sessions stay alive and the new role appears at the next sign-in.
        accounts.save(account);
        return true;
    }
}
