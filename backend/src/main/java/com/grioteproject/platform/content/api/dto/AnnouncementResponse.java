package com.grioteproject.platform.content.api.dto;

import com.grioteproject.platform.account.application.AccountSummary;
import com.grioteproject.platform.content.application.AnnouncementView;
import com.grioteproject.platform.content.domain.model.Announcement;
import com.grioteproject.platform.storage.domain.StoredFiles;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/** An announcement in the snake_case shape of the frontend. */
public record AnnouncementResponse(
        @JsonProperty("announcement_id") Long announcementId,
        @JsonProperty("author_id") Long authorId,
        String title,
        String content,
        @JsonProperty("cover_image_url") String coverImageUrl,
        String status,
        @JsonProperty("is_featured") boolean featured,
        int priority,
        @JsonProperty("published_at") Instant publishedAt,
        @JsonProperty("scheduled_at") Instant scheduledAt,
        @JsonProperty("archived_at") Instant archivedAt,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("updated_at") Instant updatedAt,
        AuthorRef author) {

    public record AuthorRef(@JsonProperty("user_id") Long userId, @JsonProperty("first_name") String firstName,
                            @JsonProperty("last_name") String lastName) {
    }

    public static AnnouncementResponse of(AnnouncementView view) {
        Announcement announcement = view.announcement();
        AccountSummary author = view.author();
        return new AnnouncementResponse(announcement.getId(), announcement.getAuthorId(), announcement.getTitle(),
                announcement.getContent(), StoredFiles.publicPath(announcement.getCoverImage()),
                announcement.getStatus().name(), announcement.isFeatured(), announcement.getPriority(),
                announcement.getPublishedAt(), announcement.getScheduledAt(), announcement.getArchivedAt(),
                announcement.getCreatedAt(),
                announcement.getUpdatedAt(),
                author == null ? null : new AuthorRef(author.id(), author.firstName(), author.lastName()));
    }
}
