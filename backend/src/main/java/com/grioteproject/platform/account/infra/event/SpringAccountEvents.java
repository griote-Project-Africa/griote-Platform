package com.grioteproject.platform.account.infra.event;

import com.grioteproject.platform.account.domain.model.AccountDeleting;
import com.grioteproject.platform.account.domain.model.AccountRegistered;
import com.grioteproject.platform.account.domain.port.AccountEvents;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/** Hands account's events to Spring, where other modules listen without account knowing them. */
@Component
public class SpringAccountEvents implements AccountEvents {

    private final ApplicationEventPublisher publisher;

    public SpringAccountEvents(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void registered(AccountRegistered event) {
        publisher.publishEvent(event);
    }

    @Override
    public void deleting(AccountDeleting event) {
        publisher.publishEvent(event);
    }
}
