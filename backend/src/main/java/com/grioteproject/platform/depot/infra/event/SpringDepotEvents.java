package com.grioteproject.platform.depot.infra.event;

import com.grioteproject.platform.depot.domain.model.DepotViewed;
import com.grioteproject.platform.depot.domain.model.DocumentDownloaded;
import com.grioteproject.platform.depot.domain.model.DocumentUploaded;
import com.grioteproject.platform.depot.domain.port.DepotEvents;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/** Hands depot's events to Spring, where analytics listens without depot knowing it. */
@Component
class SpringDepotEvents implements DepotEvents {

    private final ApplicationEventPublisher publisher;

    SpringDepotEvents(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void viewed(DepotViewed event) {
        publisher.publishEvent(event);
    }

    @Override
    public void downloaded(DocumentDownloaded event) {
        publisher.publishEvent(event);
    }

    @Override
    public void uploaded(DocumentUploaded event) {
        publisher.publishEvent(event);
    }
}
