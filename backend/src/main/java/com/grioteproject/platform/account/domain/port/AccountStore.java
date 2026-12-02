package com.grioteproject.platform.account.domain.port;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.model.AccountSearch;
import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Where accounts are kept. Emails are compared without regard to case. */
public interface AccountStore {

    Optional<Account> findById(Long id);

    Optional<Account> findByEmail(String email);

    /** One query, whatever the number of ids; unknown ids are simply absent. */
    List<Account> findAllById(Collection<Long> ids);

    /** Newest first. */
    Paged<Account> search(AccountSearch search, PageQuery page);

    /** Inserts an account without an id, updates one with an id; returns it as stored. */
    Account save(Account account);

    void delete(Long id);
}
