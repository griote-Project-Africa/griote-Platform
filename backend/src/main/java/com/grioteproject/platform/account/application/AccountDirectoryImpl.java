package com.grioteproject.platform.account.application;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.port.AccountStore;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class AccountDirectoryImpl implements AccountDirectory {
    private final AccountStore accounts;

    public AccountDirectoryImpl(AccountStore accounts) {
        this.accounts = accounts;
    }

    @Override
    public Optional<AccountSummary> find(Long id) {
        return accounts.findById(id).map(AccountSummary::of);
    }

    @Override
    public Map<Long, AccountSummary> findAll(Collection<Long> ids) {
        return accounts.findAllById(ids).stream()
                .collect(Collectors.toMap(Account::getId, AccountSummary::of, (first, second) -> first, LinkedHashMap::new));
    }
}
