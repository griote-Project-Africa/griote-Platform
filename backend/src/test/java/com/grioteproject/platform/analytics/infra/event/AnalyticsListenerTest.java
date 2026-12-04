package com.grioteproject.platform.analytics.infra.event;

import com.grioteproject.platform.analytics.application.AnalyticsRecorder;
import com.grioteproject.platform.analytics.domain.model.AnalyticsEvent;
import com.grioteproject.platform.analytics.domain.model.EntityType;
import com.grioteproject.platform.analytics.domain.model.EventType;
import com.grioteproject.platform.content.domain.model.ArticleViewed;
import com.grioteproject.platform.depot.domain.model.DepotViewed;
import com.grioteproject.platform.depot.domain.model.DocumentDownloaded;
import com.grioteproject.platform.depot.domain.model.DocumentUploaded;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AnalyticsListenerTest {

    private final List<AnalyticsEvent> recorded = new ArrayList<>();
    private final AnalyticsRecorder recorder = recorded::add;
    private final AnalyticsListener listener = new AnalyticsListener(recorder);

    @Test
    @DisplayName("a depot view is a view of a depot by the viewer, a visitor included")
    void depotViewed() {
        listener.onDepotViewed(new DepotViewed(5L, 9L));
        listener.onDepotViewed(new DepotViewed(5L, null));

        assertThat(recorded).extracting(AnalyticsEvent::type).containsOnly(EventType.VIEW);
        assertThat(recorded).extracting(AnalyticsEvent::entityType).containsOnly(EntityType.DEPOT);
        assertThat(recorded).extracting(AnalyticsEvent::entityId).containsOnly(5L);
        assertThat(recorded).extracting(AnalyticsEvent::accountId).containsExactly(9L, null);
    }

    @Test
    @DisplayName("a download is a download of the depot, remembering which document")
    void downloaded() {
        listener.onDocumentDownloaded(new DocumentDownloaded(5L, 77L));

        AnalyticsEvent event = recorded.get(0);
        assertThat(event.type()).isEqualTo(EventType.DOWNLOAD);
        assertThat(event.entityType()).isEqualTo(EntityType.DEPOT);
        assertThat(event.entityId()).isEqualTo(5L);
        assertThat(event.metadata()).containsEntry("document_id", 77L);
    }

    @Test
    @DisplayName("an upload belongs to the member who made it")
    void uploaded() {
        listener.onDocumentUploaded(new DocumentUploaded(5L, 77L, 3L));

        AnalyticsEvent event = recorded.get(0);
        assertThat(event.type()).isEqualTo(EventType.UPLOAD);
        assertThat(event.accountId()).isEqualTo(3L);
        assertThat(event.entityId()).isEqualTo(5L);
    }

    @Test
    @DisplayName("an article view is a view of an article")
    void articleViewed() {
        listener.onArticleViewed(new ArticleViewed(8L, 3L));

        AnalyticsEvent event = recorded.get(0);
        assertThat(event.type()).isEqualTo(EventType.VIEW);
        assertThat(event.entityType()).isEqualTo(EntityType.ARTICLE);
        assertThat(event.entityId()).isEqualTo(8L);
        assertThat(event.accountId()).isEqualTo(3L);
    }
}
