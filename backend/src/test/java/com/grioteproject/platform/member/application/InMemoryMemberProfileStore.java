package com.grioteproject.platform.member.application;

import com.grioteproject.platform.member.domain.model.MemberProfile;
import com.grioteproject.platform.member.domain.port.MemberProfileStore;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Keeps copies, like a database: a change that is not saved is not there when read back. */
public class InMemoryMemberProfileStore implements MemberProfileStore {

    private final Map<Long, MemberProfile> rows = new HashMap<>();

    public MemberProfile stored(Long accountId) {
        return find(accountId).orElseThrow();
    }

    @Override
    public Optional<MemberProfile> find(Long accountId) {
        return Optional.ofNullable(rows.get(accountId)).map(profile -> profile.toBuilder().build());
    }

    @Override
    public Map<Long, MemberProfile> findAll(Collection<Long> accountIds) {
        Map<Long, MemberProfile> found = new HashMap<>();
        accountIds.stream().filter(rows::containsKey).forEach(id -> found.put(id, rows.get(id).toBuilder().build()));
        return found;
    }

    @Override
    public MemberProfile save(MemberProfile profile) {
        rows.put(profile.getAccountId(), profile.toBuilder().build());
        return profile.toBuilder().build();
    }
}
