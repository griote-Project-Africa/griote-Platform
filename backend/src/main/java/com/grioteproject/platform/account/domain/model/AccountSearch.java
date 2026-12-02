package com.grioteproject.platform.account.domain.model;

/** The back-office filters; a null or blank field filters nothing. */
public record AccountSearch(Role role, String email, String name) {

    public static AccountSearch none() {
        return new AccountSearch(null, null, null);
    }
}
