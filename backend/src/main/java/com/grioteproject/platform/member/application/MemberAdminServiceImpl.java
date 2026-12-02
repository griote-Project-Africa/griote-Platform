package com.grioteproject.platform.member.application;

import com.grioteproject.platform.account.application.AccountAdminService;
import com.grioteproject.platform.account.application.AccountChanges;
import com.grioteproject.platform.account.application.AccountSummary;
import com.grioteproject.platform.account.application.NewAdmin;
import com.grioteproject.platform.account.domain.model.AccountSearch;
import com.grioteproject.platform.account.domain.model.Role;
import com.grioteproject.platform.member.domain.model.MemberProfile;
import com.grioteproject.platform.member.domain.model.ProfileChanges;
import com.grioteproject.platform.member.domain.port.MemberProfileStore;
import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;

public class MemberAdminServiceImpl implements MemberAdminService {
    private final AccountAdminService accounts;
    private final MemberProfileStore profiles;
    private final Clock clock;

    public MemberAdminServiceImpl(AccountAdminService accounts, MemberProfileStore profiles, Clock clock) {
        this.accounts = accounts;
        this.profiles = profiles;
        this.clock = clock;
    }

    @Override
    public Paged<MemberView> search(AccountSearch search, PageQuery page) {
        Paged<AccountSummary> found = accounts.search(search, page);
        // One query for the whole page, not one per row.
        Map<Long, MemberProfile> byAccount = profiles.findAll(found.items().stream().map(AccountSummary::id).toList());
        return found.map(account -> new MemberView(account, byAccount.getOrDefault(account.id(), MemberProfile.empty(account.id()))));
    }

    @Override
    public MemberView find(Long id) {
        return view(accounts.find(id));
    }

    @Override
    public MemberView createAdmin(NewAdmin admin) {
        return view(accounts.createAdmin(admin));
    }

    @Override
    public MemberView changeRole(Long actorId, Long id, Role role) {
        return view(accounts.changeRole(actorId, id, role));
    }

    @Override
    public MemberView update(Long actorId, Long id, MemberChanges changes) {
        // The profile is checked before the account is touched, so a refused value changes nothing.
        MemberProfile profile = profiles.find(id).orElseGet(() -> MemberProfile.empty(id));
        ProfileChanges requested = changes.profile() == null ? ProfileChanges.none() : changes.profile();
        profile.apply(requested, LocalDate.now(clock));
        AccountSummary account = accounts.update(actorId, id,
                new AccountChanges(changes.firstName(), changes.lastName(), changes.email(), changes.role(), changes.emailVerified()));
        return new MemberView(account, profiles.save(profile));
    }

    @Override
    public void delete(Long actorId, Long id) {
        accounts.delete(actorId, id);
    }

    private MemberView view(AccountSummary account) {
        return new MemberView(account, profiles.find(account.id()).orElseGet(() -> MemberProfile.empty(account.id())));
    }
}
