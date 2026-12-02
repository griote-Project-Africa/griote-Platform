package com.grioteproject.platform.shared.security;

import org.springframework.security.core.Authentication;

/** Reads who is calling: the principal name of a verified access token is the account id. */
public final class CurrentAccount {

    private CurrentAccount() {
    }

    public static Long id(Authentication authentication) {
        return Long.valueOf(authentication.getName());
    }
}
