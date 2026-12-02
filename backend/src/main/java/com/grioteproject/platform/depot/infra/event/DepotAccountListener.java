package com.grioteproject.platform.depot.infra.event;

import com.grioteproject.platform.account.domain.model.AccountDeleting;
import com.grioteproject.platform.depot.application.DepotService;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** An account going away takes its depots with it (the database cascades); the files are ours to remove. */
@Component
class DepotAccountListener {

    private final DepotService depots;

    DepotAccountListener(DepotService depots) {
        this.depots = depots;
    }

    @EventListener
    void onDeleting(AccountDeleting event) {
        depots.discardOwnedBy(event.accountId());
    }
}
