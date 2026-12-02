package com.grioteproject.platform.account.application;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

/** What other modules ask of accounts: who someone is, by id, never how they sign in. */
public interface AccountDirectory {

    Optional<AccountSummary> find(Long id);

    /** One query, whatever the number of ids; unknown ids are simply absent. */
    Map<Long, AccountSummary> findAll(Collection<Long> ids);
}
