package com.grioteproject.platform.member.domain.port;

import com.grioteproject.platform.member.domain.model.MemberProfile;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface MemberProfileStore {

    Optional<MemberProfile> find(Long accountId);

    /** One query, whatever the number of ids; accounts without a profile are simply absent. */
    Map<Long, MemberProfile> findAll(Collection<Long> accountIds);

    /** Creates the profile or replaces the one of this account. */
    MemberProfile save(MemberProfile profile);
}
