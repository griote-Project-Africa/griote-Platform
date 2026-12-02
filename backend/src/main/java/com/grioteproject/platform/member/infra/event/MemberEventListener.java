package com.grioteproject.platform.member.infra.event;

import com.grioteproject.platform.account.domain.model.AccountDeleting;
import com.grioteproject.platform.account.domain.model.AccountRegistered;
import com.grioteproject.platform.member.application.ProfileService;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * What the member module does when account tells the platform something. Both events are
 * delivered inside the publisher's transaction: a profile that cannot be opened undoes the
 * sign-up, and the picture file is only discarded for an account that is really going.
 */
@Component
class MemberEventListener {

    private final ProfileService profiles;

    MemberEventListener(ProfileService profiles) {
        this.profiles = profiles;
    }

    @EventListener
    void onRegistered(AccountRegistered event) {
        profiles.open(event.accountId(), event.profile());
    }

    @EventListener
    void onDeleting(AccountDeleting event) {
        profiles.discardPicture(event.accountId());
    }
}
