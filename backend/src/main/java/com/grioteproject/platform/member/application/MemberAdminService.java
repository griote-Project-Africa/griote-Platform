package com.grioteproject.platform.member.application;

import com.grioteproject.platform.account.application.NewAdmin;
import com.grioteproject.platform.account.domain.model.AccountSearch;
import com.grioteproject.platform.account.domain.model.Role;
import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;

/** The back office's view of members: accounts with their profiles. */
public interface MemberAdminService {

    Paged<MemberView> search(AccountSearch search, PageQuery page);

    MemberView find(Long id);

    MemberView createAdmin(NewAdmin admin);

    MemberView changeRole(Long actorId, Long id, Role role);

    MemberView update(Long actorId, Long id, MemberChanges changes);

    void delete(Long actorId, Long id);
}
