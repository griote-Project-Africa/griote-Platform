package com.grioteproject.platform.content.infra.persistence;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.port.AccountStore;
import com.grioteproject.platform.content.domain.model.Announcement;
import com.grioteproject.platform.content.domain.model.AnnouncementStatus;
import com.grioteproject.platform.content.domain.port.AnnouncementStore;
import com.grioteproject.platform.support.PostgresIT;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class JdbcAnnouncementStoreIT extends PostgresIT {

    @Autowired
    private AnnouncementStore announcements;
    @Autowired
    private AccountStore accounts;

    private Long admin() {
        return accounts.save(Account.builder().email("admin@example.com").passwordHash("x").firstName("A").lastName("B").build()).getId();
    }

    @Test
    @DisplayName("an announcement round-trips through every column")
    void roundTrip() {
        Long author = admin();
        Instant published = Instant.parse("2026-03-04T05:06:07Z");
        Instant archived = Instant.parse("2026-04-04T05:06:07Z");
        Announcement saved = announcements.save(Announcement.builder().authorId(author).title("Titre").content("Message")
                .coverImage("/api/files/c.png").status(AnnouncementStatus.ARCHIVED).featured(true).priority(7)
                .publishedAt(published).archivedAt(archived).build());

        Announcement read = announcements.findById(saved.getId()).orElseThrow();

        assertThat(read.getAuthorId()).isEqualTo(author);
        assertThat(read.getTitle()).isEqualTo("Titre");
        assertThat(read.getContent()).isEqualTo("Message");
        assertThat(read.getCoverImage()).isEqualTo("/api/files/c.png");
        assertThat(read.getStatus()).isEqualTo(AnnouncementStatus.ARCHIVED);
        assertThat(read.isFeatured()).isTrue();
        assertThat(read.getPriority()).isEqualTo(7);
        assertThat(read.getPublishedAt()).isEqualTo(published);
        assertThat(read.getArchivedAt()).isEqualTo(archived);
    }

    @Test
    @DisplayName("an update rewrites the row")
    void update() {
        Announcement saved = announcements.save(Announcement.builder().authorId(admin()).title("Titre").content("Message").build());

        Announcement edited = announcements.findById(saved.getId()).orElseThrow();
        edited.setTitle("Autre");
        edited.setFeatured(true);
        edited.publish(Instant.parse("2026-01-01T00:00:00Z"));
        announcements.save(edited);

        Announcement read = announcements.findById(saved.getId()).orElseThrow();
        assertThat(read.getTitle()).isEqualTo("Autre");
        assertThat(read.isFeatured()).isTrue();
        assertThat(read.getStatus()).isEqualTo(AnnouncementStatus.PUBLISHED);
        assertThat(read.getPublishedAt()).isEqualTo(Instant.parse("2026-01-01T00:00:00Z"));
    }

    @Test
    @DisplayName("the public list holds published announcements, most recent first; the back office list holds all, newest created first")
    void lists() {
        Long author = admin();
        Announcement draft = announcements.save(Announcement.builder().authorId(author).title("Brouillon").content("x").build());
        Announcement old = announcements.save(Announcement.builder().authorId(author).title("Ancienne").content("x")
                .status(AnnouncementStatus.PUBLISHED).publishedAt(Instant.parse("2026-01-01T00:00:00Z")).build());
        Announcement recent = announcements.save(Announcement.builder().authorId(author).title("Récente").content("x")
                .status(AnnouncementStatus.PUBLISHED).publishedAt(Instant.parse("2026-02-01T00:00:00Z")).build());

        assertThat(announcements.findPublished()).extracting(Announcement::getId).containsExactly(recent.getId(), old.getId());
        assertThat(announcements.findAll()).extracting(Announcement::getId).containsExactly(recent.getId(), old.getId(), draft.getId());
    }

    @Test
    @DisplayName("deleting an announcement removes it; deleting its author keeps it without one")
    void removal() {
        Long author = admin();
        Announcement one = announcements.save(Announcement.builder().authorId(author).title("Un").content("x").build());
        Announcement two = announcements.save(Announcement.builder().authorId(author).title("Deux").content("x").build());

        announcements.delete(one.getId());
        accounts.delete(author);

        assertThat(announcements.findById(one.getId())).isEmpty();
        assertThat(announcements.findById(two.getId()).orElseThrow().getAuthorId()).isNull();
    }

    @Test
    @DisplayName("the publication date round-trips, and only the drafts that are due go online")
    void publishDue() {
        Long author = admin();
        Instant now = Instant.parse("2026-06-01T10:00:00Z");
        Long due = scheduled(author, AnnouncementStatus.DRAFT, now);
        Long later = scheduled(author, AnnouncementStatus.DRAFT, now.plusSeconds(60));
        Long archived = scheduled(author, AnnouncementStatus.ARCHIVED, now.minusSeconds(60));
        assertThat(announcements.findById(later).orElseThrow().getScheduledAt()).isEqualTo(now.plusSeconds(60));

        assertThat(announcements.publishDue(now)).isEqualTo(1);

        Announcement published = announcements.findById(due).orElseThrow();
        assertThat(published.getStatus()).isEqualTo(AnnouncementStatus.PUBLISHED);
        assertThat(published.getPublishedAt()).isEqualTo(now);
        assertThat(published.getUpdatedAt()).isEqualTo(now);
        assertThat(published.getScheduledAt()).isNull();
        assertThat(announcements.findById(later).orElseThrow().getStatus()).isEqualTo(AnnouncementStatus.DRAFT);
        assertThat(announcements.findById(archived).orElseThrow().getStatus()).isEqualTo(AnnouncementStatus.ARCHIVED);
        assertThat(announcements.publishDue(now)).isZero();
    }

    private Long scheduled(Long author, AnnouncementStatus status, Instant at) {
        return announcements.save(Announcement.builder().authorId(author).title("Titre").content("Message")
                .status(status).scheduledAt(at).build()).getId();
    }
}
