package com.grioteproject.platform.account.application;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.model.Role;

import java.time.Instant;

/** What other modules and the API may know of an account: everything but the password hash. */
public record AccountSummary(Long id, String email, String firstName, String lastName, Role role,
                             boolean emailVerified, Instant createdAt, Instant updatedAt) {

    public static AccountSummary of(Account account) {
        return new AccountSummary(account.getId(), account.getEmail(), account.getFirstName(), account.getLastName(),
                account.getRole(), account.isEmailVerified(), account.getCreatedAt(), account.getUpdatedAt());
    }
}
