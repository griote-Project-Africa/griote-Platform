package com.grioteproject.platform.account.domain.port;

import com.grioteproject.platform.account.domain.model.AccountDeleting;
import com.grioteproject.platform.account.domain.model.AccountRegistered;

/** What account tells the rest of the platform; who listens is not its concern. */
public interface AccountEvents {

    void registered(AccountRegistered event);

    void deleting(AccountDeleting event);
}
