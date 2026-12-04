package com.grioteproject.platform.shared.security;

import com.grioteproject.platform.shared.publication.Viewer;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;

/** Reads who is calling: the principal name of a verified access token is the account id. */
public final class CurrentAccount {

    private CurrentAccount() {
    }

    public static Long id(Authentication authentication) {
        return Long.valueOf(authentication.getName());
    }

    /** The viewer behind a request that may be anonymous: public routes get a null authentication. */
    public static Viewer viewer(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || AuthorityUtils.authorityListToSet(authentication.getAuthorities()).contains("ROLE_ANONYMOUS")) {
            return Viewer.anonymous();
        }
        boolean admin = AuthorityUtils.authorityListToSet(authentication.getAuthorities()).contains("ROLE_ADMIN");
        return new Viewer(id(authentication), admin);
    }
}
