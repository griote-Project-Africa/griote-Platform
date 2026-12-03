package com.grioteproject.platform.content.application;

import com.grioteproject.platform.content.domain.port.AnnouncementStore;
import com.grioteproject.platform.content.domain.port.ArticleStore;

import java.time.Clock;
import java.time.Instant;

public class ScheduledPublicationImpl implements ScheduledPublication {
    private final ArticleStore articles;
    private final AnnouncementStore announcements;
    private final Clock clock;

    public ScheduledPublicationImpl(ArticleStore articles, AnnouncementStore announcements, Clock clock) {
        this.articles = articles;
        this.announcements = announcements;
        this.clock = clock;
    }

    @Override
    public int publishDue() {
        Instant now = clock.instant();
        return articles.publishDue(now) + announcements.publishDue(now);
    }
}
