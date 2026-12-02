package com.grioteproject.platform.member.application;

import com.grioteproject.platform.account.application.AccountSummary;
import com.grioteproject.platform.member.domain.model.MemberProfile;

/** An account with its profile: what the profile page and the back-office list show. */
public record MemberView(AccountSummary account, MemberProfile profile) {
}
