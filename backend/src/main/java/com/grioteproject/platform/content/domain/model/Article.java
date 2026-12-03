package com.grioteproject.platform.content.domain.model;

import com.grioteproject.platform.shared.exception.BadRequestException;
import com.grioteproject.platform.shared.publication.ReviewStatus;
import com.grioteproject.platform.shared.publication.Reviewed;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * A blog post written by the foundation's team. Its tags are held by id, its category by id; its state in the review is a
 * {@link Reviewed}, shared with depots.
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Article {

    private Long id;

    private Long authorId;

    private Long categoryId;

    @Builder.Default
    private ArticleKind kind = ArticleKind.OTHER;

    private String title;

    private String slug;

    private String subtitle;

    /** HTML written by the editor of the interface. */
    private String content;

    /** A path under /api/files or an outside URL, or null. */
    private String coverImage;

    @Builder.Default
    private Reviewed review = Reviewed.draft();

    /** When it goes online by itself, or null. Only something not yet published can have one. */
    private Instant scheduledAt;

    /** Derived from the content every time it changes, never given by a client. */
    @Builder.Default
    private int readTimeMinutes = 1;

    private long viewCount;

    @Builder.Default
    private List<Long> tagIds = new ArrayList<>();

    @Builder.Default
    private Instant createdAt = Instant.now();

    @Builder.Default
    private Instant updatedAt = Instant.now();

    public boolean isPublished() {
        return review.isPublished();
    }

    /** A decision taken by hand replaces the schedule; sending it to review does not. */
    public void moveTo(Reviewed next) {
        review = next;
        if (!isSchedulable(next.status())) scheduledAt = null;
    }

    public void schedule(Instant at, Instant now) {
        if (!isSchedulable(review.status())) {
            throw new BadRequestException("Seul un article qui n'a pas encore été mis en ligne peut être programmé.");
        }
        scheduledAt = PublicationDate.ahead(at, now);
    }

    public void unschedule() {
        if (scheduledAt == null) throw new BadRequestException("Cet article n'est pas programmé.");
        scheduledAt = null;
    }

    private static boolean isSchedulable(ReviewStatus status) {
        return status == ReviewStatus.DRAFT || status == ReviewStatus.PENDING;
    }

    public void rewrite(String newContent) {
        this.content = newContent;
        this.readTimeMinutes = ReadingTime.minutes(newContent);
    }
}
