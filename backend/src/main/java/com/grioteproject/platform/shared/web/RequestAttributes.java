package com.grioteproject.platform.shared.web;

/** Names of the request attributes modules use to tell the analytics filter what they decided. */
public final class RequestAttributes {

    /** The id of the account a sign-in or a sign-up just resolved: the request carries no token yet. */
    public static final String ACCOUNT_ID = "griote.account-id";

    private RequestAttributes() {
    }
}
