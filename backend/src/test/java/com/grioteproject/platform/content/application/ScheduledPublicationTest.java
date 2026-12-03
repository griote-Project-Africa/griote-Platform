package com.grioteproject.platform.content.application;

import com.grioteproject.platform.content.domain.model.AnnouncementStatus;
import com.grioteproject.platform.shared.publication.ReviewStatus;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class ScheduledPublicationTest {

    private final ContentFixture f = new ContentFixture();
    private final ScheduledPublication publication = new ScheduledPublicationImpl(f.articles, f.announcements, f.time);
    private final AnnouncementService scheduledAnnouncements = new AnnouncementServiceImpl(f.announcements, f.directory, f.storage, f.time);
    private final ArticleReviewService scheduledArticles = new ArticleReviewServiceImpl(f.articles, f.taxonomy, f.directory, f.mail, f.time);

    @Test
    @DisplayName("an article and an announcement go online once their time has come, not before")
    void publishesWhatIsDue() {
        Long article = f.draft(f.author, "Titre").article().getId();
        Long announcement = scheduledAnnouncements.create(f.admin.getId(),
                new AnnouncementDraft("Titre", "Message", false, 0), null).announcement().getId();
        Instant later = f.time.instant().plus(Duration.ofHours(2));
        scheduledArticles.schedule(article, later);
        scheduledAnnouncements.schedule(announcement, later);

        f.time.advance(Duration.ofHours(1));
        assertThat(publication.publishDue()).isZero();

        f.time.advance(Duration.ofHours(1));
        assertThat(publication.publishDue()).isEqualTo(2);
        assertThat(f.articles.stored(article).getReview().status()).isEqualTo(ReviewStatus.PUBLISHED);
        assertThat(f.articles.stored(article).getReview().publishedAt()).isEqualTo(later);
        assertThat(f.announcements.stored(announcement).getStatus()).isEqualTo(AnnouncementStatus.PUBLISHED);
        assertThat(publication.publishDue()).isZero();
    }
}
