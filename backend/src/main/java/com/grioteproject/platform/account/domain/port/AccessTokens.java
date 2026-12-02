package com.grioteproject.platform.account.domain.port;

import com.grioteproject.platform.account.domain.model.Account;

/** Issues the short-lived bearer token an account presents on every request. */
public interface AccessTokens {

    String issue(Account account);
}
