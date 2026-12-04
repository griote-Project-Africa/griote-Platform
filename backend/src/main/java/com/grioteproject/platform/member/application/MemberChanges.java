package com.grioteproject.platform.member.application;

import com.grioteproject.platform.account.domain.model.Role;
import com.grioteproject.platform.member.domain.model.ProfileChanges;

/** An admin's edit of a member: account details and profile together; a null field stays as it is. */
public record MemberChanges(String firstName, String lastName, String email, Role role, Boolean emailVerified,
                            ProfileChanges profile) {
}
