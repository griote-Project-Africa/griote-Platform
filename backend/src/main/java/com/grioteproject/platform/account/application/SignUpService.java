package com.grioteproject.platform.account.application;

public interface SignUpService {

    /** Creates a member account, opens its profile and sends the verification link. */
    AccountSummary register(Registration registration);
}
