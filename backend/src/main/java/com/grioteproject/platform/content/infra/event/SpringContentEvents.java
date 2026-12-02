package com.grioteproject.platform.content.infra.event;

import com.grioteproject.platform.content.domain.model.ArticleViewed;
import com.grioteproject.platform.content.domain.port.ContentEvents;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/** Hands content's events to Spring, where analytics listens without content knowing it. */
@Component
class SpringContentEvents implements ContentEvents {

    private final ApplicationEventPublisher publisher;

    SpringContentEvents(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void viewed(ArticleViewed event) {
        publisher.publishEvent(event);
    }
}
