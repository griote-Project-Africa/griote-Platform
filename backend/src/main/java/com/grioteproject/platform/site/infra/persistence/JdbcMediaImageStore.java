package com.grioteproject.platform.site.infra.persistence;

import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;
import com.grioteproject.platform.site.domain.model.MediaImage;
import com.grioteproject.platform.site.domain.port.MediaImageStore;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static com.grioteproject.platform.shared.persistence.JdbcValues.at;
import static com.grioteproject.platform.shared.persistence.JdbcValues.instant;
import static com.grioteproject.platform.shared.persistence.JdbcValues.longOrNull;

@Component
class JdbcMediaImageStore implements MediaImageStore {

    private static final String COLUMNS = "id, url, name, content_type, size_bytes, uploaded_by, created_at";
    private static final String MATCHING = " WHERE (:search::text IS NULL OR strpos(lower(name), lower(:search::text)) > 0)";

    private static final RowMapper<MediaImage> ROW = (row, number) -> new MediaImage(
            row.getLong("id"),
            row.getString("url"),
            row.getString("name"),
            row.getString("content_type"),
            row.getLong("size_bytes"),
            longOrNull(row, "uploaded_by"),
            instant(row, "created_at"));

    private final JdbcClient jdbc;

    JdbcMediaImageStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public MediaImage save(MediaImage image) {
        if (image.id() != null) {
            int updated = jdbc.sql("UPDATE media_images SET name = :name WHERE id = :id")
                    .param("name", image.name()).param("id", image.id()).update();
            if (updated == 0) throw new IllegalStateException("No image " + image.id() + " to update");
            return image;
        }
        Long id = jdbc.sql("""
                        INSERT INTO media_images (url, name, content_type, size_bytes, uploaded_by, created_at)
                        VALUES (:url, :name, :type, :size, :uploader, :createdAt)
                        RETURNING id""")
                .param("url", image.url())
                .param("name", image.name())
                .param("type", image.contentType())
                .param("size", image.sizeBytes())
                .param("uploader", image.uploadedBy())
                .param("createdAt", at(image.createdAt()))
                .query(Long.class)
                .single();
        return new MediaImage(id, image.url(), image.name(), image.contentType(), image.sizeBytes(), image.uploadedBy(),
                image.createdAt());
    }

    @Override
    public Optional<MediaImage> findById(Long id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM media_images WHERE id = :id").param("id", id).query(ROW).optional();
    }

    @Override
    public Paged<MediaImage> findPage(String search, PageQuery page) {
        AtomicLong total = new AtomicLong();
        List<MediaImage> items = jdbc.sql("SELECT " + COLUMNS + ", count(*) OVER () AS total FROM media_images" + MATCHING
                        + " ORDER BY created_at DESC, id DESC LIMIT :size OFFSET :offset")
                .param("search", search)
                .param("size", page.size())
                .param("offset", (long) page.page() * page.size())
                .query((row, number) -> {
                    total.set(row.getLong("total"));
                    return ROW.mapRow(row, number);
                })
                .list();
        // A page past the end has no row to carry the total.
        if (items.isEmpty() && page.page() > 0) {
            total.set(jdbc.sql("SELECT count(*) FROM media_images" + MATCHING)
                    .params(Collections.singletonMap("search", search))
                    .query(Long.class).single());
        }
        return new Paged<>(items, page.page(), page.size(), total.get());
    }

    @Override
    public void delete(Long id) {
        jdbc.sql("DELETE FROM media_images WHERE id = :id").param("id", id).update();
    }
}
