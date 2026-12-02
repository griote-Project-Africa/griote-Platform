package com.grioteproject.platform.account.application;

import com.grioteproject.platform.account.domain.model.AccountSearch;
import com.grioteproject.platform.account.domain.model.Role;
import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;

/** The back office's view of accounts. Every method is for an admin; the actor is told apart from the target. */
public interface AccountAdminService {

    Paged<AccountSummary> search(AccountSearch search, PageQuery page);

    AccountSummary find(Long id);

    /** An admin account is born verified: nobody is going to click a link for it. */
    AccountSummary createAdmin(NewAdmin admin);

    AccountSummary changeRole(Long actorId, Long id, Role role);

    AccountSummary update(Long actorId, Long id, AccountChanges changes);

    void delete(Long actorId, Long id);
}
