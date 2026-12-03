package com.grioteproject.platform.content.infra.persistence;

import com.grioteproject.platform.content.domain.model.Announcement;
import com.grioteproject.platform.content.domain.model.AnnouncementStatus;
import com.grioteproject.platform.content.domain.port.AnnouncementStore;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.grioteproject.platform.shared.persistence.JdbcValues.at;
import static com.grioteproject.platform.shared.persistence.JdbcValues.enumOf;
import static com.grioteproject.platform.shared.persistence.JdbcValues.instant;
import static com.grioteproject.platform.shared.persistence.JdbcValues.longOrNull;

@Component
class JdbcAnnouncementStore implements AnnouncementStore {

    private static final String COLUMNS = """
            id, author_id, title, content, cover_image, status, is_featured, priority, published_at, archived_at,
            scheduled_at, created_at, updated_at""";

    private static final RowMapper<Announcement> ROW = (row, number) -> Announcement.builder()
            .id(row.getLong("id"))
            .authorId(longOrNull(row, "author_id"))
            .title(row.getString("title"))
            .content(row.getString("content"))
            .coverImage(row.getString("cover_image"))
            .status(enumOf(row, "status", AnnouncementStatus.class))
            .featured(row.getBoolean("is_featured"))
            .priority(row.getInt("priority"))
            .publishedAt(instant(row, "published_at"))
            .archivedAt(instant(row, "archived_at"))
            .scheduledAt(instant(row, "scheduled_at"))
            .createdAt(instant(row, "created_at"))
            .updatedAt(instant(row, "updated_at"))
            .build();

    private final JdbcClient jdbc;

    JdbcAnnouncementStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Announcement> findById(Long id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM announcements WHERE id = :id").param("id", id).query(ROW).optional();
    }

    @Override
    public List<Announcement> findAll() {
        return jdbc.sql("SELECT " + COLUMNS + " FROM announcements ORDER BY created_at DESC, id DESC").query(ROW).list();
    }

    @Override
    public List<Announcement> findPublished() {
        return jdbc.sql("SELECT " + COLUMNS + " FROM announcements WHERE status = 'PUBLISHED' ORDER BY published_at DESC, id DESC")
                .query(ROW).list();
    }

    @Override
    public Announcement save(Announcement announcement) {
        Map<String, Object> params = new HashMap<>();
        params.put("author", announcement.getAuthorId());
        params.put("title", announcement.getTitle());
        params.put("content", announcement.getContent());
        params.put("cover", announcement.getCoverImage());
        params.put("status", announcement.getStatus().name());
        params.put("featured", announcement.isFeatured());
        params.put("priority", announcement.getPriority());
        params.put("publishedAt", at(announcement.getPublishedAt()));
        params.put("archivedAt", at(announcement.getArchivedAt()));
        params.put("scheduledAt", at(announcement.getScheduledAt()));
        params.put("updatedAt", at(announcement.getUpdatedAt()));
        Long id = announcement.getId();
        if (id == null) {
            params.put("createdAt", at(announcement.getCreatedAt()));
            id = jdbc.sql("""
                    INSERT INTO announcements (author_id, title, content, cover_image, status, is_featured, priority,
                                               published_at, archived_at, scheduled_at, created_at, updated_at)
                    VALUES (:author, :title, :content, :cover, :status, :featured, :priority, :publishedAt, :archivedAt,
                            :scheduledAt, :createdAt, :updatedAt)
                    RETURNING id""").params(params).query(Long.class).single();
        } else {
            params.put("id", id);
            int updated = jdbc.sql("""
                    UPDATE announcements SET title = :title, content = :content, cover_image = :cover, status = :status,
                           is_featured = :featured, priority = :priority, published_at = :publishedAt,
                           archived_at = :archivedAt, scheduled_at = :scheduledAt, updated_at = :updatedAt
                    WHERE id = :id""").params(params).update();
            if (updated == 0) throw new IllegalStateException("No announcement " + id + " to update");
        }
        return announcement.toBuilder().id(id).build();
    }

    @Override
    public int publishDue(Instant now) {
        return jdbc.sql("""
                UPDATE announcements SET status = 'PUBLISHED', published_at = :now, archived_at = NULL,
                       scheduled_at = NULL, updated_at = :now
                WHERE scheduled_at <= :now AND status = 'DRAFT'""").param("now", at(now)).update();
    }

    @Override
    public void delete(Long id) {
        jdbc.sql("DELETE FROM announcements WHERE id = :id").param("id", id).update();
    }
}
