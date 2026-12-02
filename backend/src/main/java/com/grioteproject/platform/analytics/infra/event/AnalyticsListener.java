package com.grioteproject.platform.analytics.infra.event;

import com.grioteproject.platform.analytics.application.AnalyticsRecorder;
import com.grioteproject.platform.analytics.domain.model.AnalyticsEvent;
import com.grioteproject.platform.analytics.domain.model.EntityType;
import com.grioteproject.platform.analytics.domain.model.EventType;
import com.grioteproject.platform.analytics.infra.web.RequestOrigins;
import com.grioteproject.platform.content.domain.model.ArticleViewed;
import com.grioteproject.platform.depot.domain.model.DepotViewed;
import com.grioteproject.platform.depot.domain.model.DocumentDownloaded;
import com.grioteproject.platform.depot.domain.model.DocumentUploaded;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Turns what other modules announce into events. It runs in the transaction of the action it
 * records, so a view is counted if and only if it is recorded; the insert cannot fail on data, as
 * its only reference is an account that exists.
 */
@Component
class AnalyticsListener {

    private final AnalyticsRecorder recorder;

    AnalyticsListener(AnalyticsRecorder recorder) {
        this.recorder = recorder;
    }

    @EventListener
    void onDepotViewed(DepotViewed event) {
        recorder.record(AnalyticsEvent.of(EventType.VIEW, event.viewerId(), RequestOrigins.current())
                .about(EntityType.DEPOT, event.depotId()));
    }

    @EventListener
    void onDocumentDownloaded(DocumentDownloaded event) {
        recorder.record(AnalyticsEvent.of(EventType.DOWNLOAD, null, RequestOrigins.current())
                .about(EntityType.DEPOT, event.depotId()).with(Map.of("document_id", event.documentId())));
    }

    @EventListener
    void onDocumentUploaded(DocumentUploaded event) {
        recorder.record(AnalyticsEvent.of(EventType.UPLOAD, event.uploaderId(), RequestOrigins.current())
                .about(EntityType.DEPOT, event.depotId()).with(Map.of("document_id", event.documentId())));
    }

    @EventListener
    void onArticleViewed(ArticleViewed event) {
        recorder.record(AnalyticsEvent.of(EventType.VIEW, event.viewerId(), RequestOrigins.current())
                .about(EntityType.ARTICLE, event.articleId()));
    }
}
