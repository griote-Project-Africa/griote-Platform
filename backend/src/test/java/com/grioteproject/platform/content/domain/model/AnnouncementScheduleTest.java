package com.grioteproject.platform.content.domain.model;

import com.grioteproject.platform.shared.exception.BadRequestException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AnnouncementScheduleTest {

    private static final Instant NOW = Instant.parse("2026-06-01T10:00:00Z");
    private static final Instant LATER = NOW.plus(Duration.ofDays(2));

    private static Announcement announcement(AnnouncementStatus status) {
        return Announcement.builder().status(status).build();
    }

    @Test
    @DisplayName("only a draft is scheduled, for a time ahead")
    void draftAhead() {
        Announcement draft = announcement(AnnouncementStatus.DRAFT);

        assertThatThrownBy(() -> draft.schedule(NOW, NOW)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> announcement(AnnouncementStatus.PUBLISHED).schedule(LATER, NOW))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> announcement(AnnouncementStatus.ARCHIVED).schedule(LATER, NOW))
                .isInstanceOf(BadRequestException.class);

        draft.schedule(LATER, NOW);
        assertThat(draft.getScheduledAt()).isEqualTo(LATER);
        assertThat(draft.isPublished()).isFalse();
    }

    @Test
    @DisplayName("publishing or archiving by hand drops the schedule")
    void decisionsReplaceTheSchedule() {
        Announcement published = announcement(AnnouncementStatus.DRAFT);
        published.schedule(LATER, NOW);
        published.publish(NOW);
        assertThat(published.getScheduledAt()).isNull();

        Announcement archived = announcement(AnnouncementStatus.DRAFT);
        archived.schedule(LATER, NOW);
        archived.archive(NOW);
        assertThat(archived.getScheduledAt()).isNull();
    }

    @Test
    @DisplayName("only a scheduled announcement can be taken off the schedule")
    void unschedule() {
        Announcement announcement = announcement(AnnouncementStatus.DRAFT);
        assertThatThrownBy(announcement::unschedule).isInstanceOf(BadRequestException.class);

        announcement.schedule(LATER, NOW);
        announcement.unschedule();

        assertThat(announcement.getScheduledAt()).isNull();
    }
}
