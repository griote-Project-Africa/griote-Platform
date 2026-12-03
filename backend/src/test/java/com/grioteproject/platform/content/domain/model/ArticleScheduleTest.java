package com.grioteproject.platform.content.domain.model;

import com.grioteproject.platform.shared.exception.BadRequestException;
import com.grioteproject.platform.shared.publication.ReviewStatus;
import com.grioteproject.platform.shared.publication.Reviewed;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ArticleScheduleTest {

    private static final Instant NOW = Instant.parse("2026-06-01T10:00:00Z");
    private static final Instant LATER = NOW.plus(Duration.ofDays(2));

    private static Article article(ReviewStatus status) {
        return Article.builder().review(Reviewed.ofStatus(status)).build();
    }

    @Test
    @DisplayName("a draft is scheduled for a time ahead, never for the past or for now")
    void ahead() {
        Article draft = article(ReviewStatus.DRAFT);

        assertThatThrownBy(() -> draft.schedule(NOW, NOW)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> draft.schedule(NOW.minusSeconds(1), NOW)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> draft.schedule(null, NOW)).isInstanceOf(BadRequestException.class);

        draft.schedule(LATER, NOW);
        assertThat(draft.getScheduledAt()).isEqualTo(LATER);
        assertThat(draft.isPublished()).isFalse();
    }

    @Test
    @DisplayName("what is online, archived or refused cannot be scheduled")
    void notWhatWasPublished() {
        assertThatThrownBy(() -> article(ReviewStatus.PUBLISHED).schedule(LATER, NOW)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> article(ReviewStatus.ARCHIVED).schedule(LATER, NOW)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> article(ReviewStatus.REJECTED).schedule(LATER, NOW)).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("publishing, rejecting or archiving by hand drops the schedule; submitting keeps it")
    void decisionsReplaceTheSchedule() {
        Article article = article(ReviewStatus.DRAFT);
        article.schedule(LATER, NOW);

        article.moveTo(Reviewed.ofStatus(ReviewStatus.PENDING));
        assertThat(article.getScheduledAt()).isEqualTo(LATER);

        article.moveTo(article.getReview().approve(NOW));
        assertThat(article.getScheduledAt()).isNull();
    }

    @Test
    @DisplayName("only a scheduled article can be taken off the schedule")
    void unschedule() {
        Article article = article(ReviewStatus.DRAFT);
        assertThatThrownBy(article::unschedule).isInstanceOf(BadRequestException.class);

        article.schedule(LATER, NOW);
        article.unschedule();

        assertThat(article.getScheduledAt()).isNull();
    }
}
