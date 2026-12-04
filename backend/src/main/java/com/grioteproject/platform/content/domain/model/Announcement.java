package com.grioteproject.platform.content.domain.model;

import com.grioteproject.platform.shared.exception.BadRequestException;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** A message from the platform's team, written by an admin. Only published ones are public. */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Announcement {

    private Long id;

    /** Null once the admin who wrote it has left. */
    private Long authorId;

    private String title;

    private String content;

    private String coverImage;

    @Builder.Default
    private AnnouncementStatus status = AnnouncementStatus.DRAFT;

    private boolean featured;

    private int priority;

    private Instant publishedAt;

    private Instant archivedAt;

    /** When it goes online by itself, or null. */
    private Instant scheduledAt;

    @Builder.Default
    private Instant createdAt = Instant.now();

    @Builder.Default
    private Instant updatedAt = Instant.now();

    public boolean isPublished() {
        return status == AnnouncementStatus.PUBLISHED;
    }

    public void publish(Instant now) {
        if (isPublished()) throw new BadRequestException("Cette annonce est déjà publiée.");
        status = AnnouncementStatus.PUBLISHED;
        publishedAt = now;
        archivedAt = null;
        scheduledAt = null;
    }

    public void archive(Instant now) {
        status = AnnouncementStatus.ARCHIVED;
        archivedAt = now;
        scheduledAt = null;
    }

    public void schedule(Instant at, Instant now) {
        if (status != AnnouncementStatus.DRAFT) {
            throw new BadRequestException("Seul un brouillon peut être programmé.");
        }
        scheduledAt = PublicationDate.ahead(at, now);
    }

    public void unschedule() {
        if (scheduledAt == null) throw new BadRequestException("Cette annonce n'est pas programmée.");
        scheduledAt = null;
    }
}
