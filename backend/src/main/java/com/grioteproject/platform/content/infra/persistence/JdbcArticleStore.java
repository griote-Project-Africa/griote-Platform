package com.grioteproject.platform.content.infra.persistence;

import com.grioteproject.platform.content.domain.model.Article;
import com.grioteproject.platform.content.domain.model.ArticleKind;
import com.grioteproject.platform.content.domain.model.ArticleSearch;
import com.grioteproject.platform.content.domain.port.ArticleStore;
import com.grioteproject.platform.shared.publication.ReviewStatus;
import com.grioteproject.platform.shared.publication.Reviewed;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.grioteproject.platform.shared.persistence.JdbcValues.at;
import static com.grioteproject.platform.shared.persistence.JdbcValues.enumOf;
import static com.grioteproject.platform.shared.persistence.JdbcValues.instant;
import static com.grioteproject.platform.shared.persistence.JdbcValues.longOrNull;

@Component
class JdbcArticleStore implements ArticleStore {

    private static final String COLUMNS = """
            id, author_id, category_id, kind, title, slug, subtitle, content, cover_image, status, rejection_reason,
            read_time_minutes, view_count, published_at, scheduled_at, created_at, updated_at""";

    private static final RowMapper<Article> ROW = (row, number) -> Article.builder()
            .id(row.getLong("id"))
            .authorId(row.getLong("author_id"))
            .categoryId(longOrNull(row, "category_id"))
            .kind(enumOf(row, "kind", ArticleKind.class))
            .title(row.getString("title"))
            .slug(row.getString("slug"))
            .subtitle(row.getString("subtitle"))
            .content(row.getString("content"))
            .coverImage(row.getString("cover_image"))
            .review(new Reviewed(enumOf(row, "status", ReviewStatus.class), row.getString("rejection_reason"),
                    instant(row, "published_at")))
            .scheduledAt(instant(row, "scheduled_at"))
            .readTimeMinutes(row.getInt("read_time_minutes"))
            .viewCount(row.getLong("view_count"))
            .createdAt(instant(row, "created_at"))
            .updatedAt(instant(row, "updated_at"))
            .build();

    private final JdbcClient jdbc;

    JdbcArticleStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Article> findById(Long id) {
        List<Article> found = jdbc.sql("SELECT " + COLUMNS + " FROM articles WHERE id = :id").param("id", id).query(ROW).list();
        return found.isEmpty() ? Optional.empty() : Optional.of(withTags(found).get(0));
    }

    @Override
    public List<Article> search(ArticleSearch search) {
        Map<String, Object> params = new HashMap<>();
        String where = where(search, params);
        return withTags(jdbc.sql("SELECT " + COLUMNS + " FROM articles" + where + " ORDER BY created_at DESC, id DESC")
                .params(params).query(ROW).list());
    }

    @Override
    public long count(ArticleSearch search) {
        Map<String, Object> params = new HashMap<>();
        return jdbc.sql("SELECT count(*) FROM articles" + where(search, params)).params(params).query(Long.class).single();
    }

    private static String where(ArticleSearch search, Map<String, Object> params) {
        List<String> clauses = new ArrayList<>();
        if (!search.everything()) {
            if (search.visibleTo() == null) {
                clauses.add("status = 'PUBLISHED'");
            } else {
                clauses.add("(status = 'PUBLISHED' OR author_id = :visibleTo)");
                params.put("visibleTo", search.visibleTo());
            }
        }
        if (search.authorId() != null) {
            clauses.add("author_id = :author");
            params.put("author", search.authorId());
        }
        if (search.categoryId() != null) {
            clauses.add("category_id = :category");
            params.put("category", search.categoryId());
        }
        if (search.kind() != null) {
            clauses.add("kind = :kind");
            params.put("kind", search.kind().name());
        }
        if (search.status() != null) {
            clauses.add("status = :status");
            params.put("status", search.status().name());
        }
        return clauses.isEmpty() ? "" : " WHERE " + String.join(" AND ", clauses);
    }

    /** Tags of all the articles at once: one query, not one per article. */
    private List<Article> withTags(List<Article> articles) {
        if (articles.isEmpty()) return articles;
        Long[] ids = articles.stream().map(Article::getId).toArray(Long[]::new);
        Map<Long, List<Long>> tags = new HashMap<>();
        jdbc.sql("SELECT article_id, tag_id FROM article_tags WHERE article_id = ANY(:ids) ORDER BY tag_id")
                .param("ids", ids)
                .query((row, number) -> {
                    tags.computeIfAbsent(row.getLong("article_id"), key -> new ArrayList<>()).add(row.getLong("tag_id"));
                    return null;
                }).list();
        articles.forEach(article -> article.setTagIds(tags.getOrDefault(article.getId(), new ArrayList<>())));
        return articles;
    }

    @Override
    public boolean slugTaken(String slug) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM articles WHERE slug = :slug)").param("slug", slug).query(Boolean.class).single();
    }

    @Override
    public Article save(Article article) {
        Map<String, Object> params = new HashMap<>();
        params.put("author", article.getAuthorId());
        params.put("category", article.getCategoryId());
        params.put("kind", article.getKind().name());
        params.put("title", article.getTitle());
        params.put("subtitle", article.getSubtitle());
        params.put("content", article.getContent());
        params.put("cover", article.getCoverImage());
        params.put("status", article.getReview().status().name());
        params.put("reason", article.getReview().rejectionReason());
        params.put("readTime", article.getReadTimeMinutes());
        params.put("publishedAt", at(article.getReview().publishedAt()));
        params.put("scheduledAt", at(article.getScheduledAt()));
        params.put("updatedAt", at(article.getUpdatedAt()));
        Long id = article.getId();
        if (id == null) {
            params.put("slug", article.getSlug());
            params.put("createdAt", at(article.getCreatedAt()));
            id = jdbc.sql("""
                    INSERT INTO articles (author_id, category_id, kind, title, slug, subtitle, content, cover_image, status,
                                          rejection_reason, read_time_minutes, published_at, scheduled_at, created_at,
                                          updated_at)
                    VALUES (:author, :category, :kind, :title, :slug, :subtitle, :content, :cover, :status, :reason, :readTime,
                            :publishedAt, :scheduledAt, :createdAt, :updatedAt)
                    RETURNING id""").params(params).query(Long.class).single();
        } else {
            params.put("id", id);
            // The slug never changes after creation: shared links keep working. The view count is
            // never written from here either, so a save holding an older copy cannot undo a count.
            int updated = jdbc.sql("""
                    UPDATE articles SET category_id = :category, kind = :kind, title = :title, subtitle = :subtitle, content = :content,
                           cover_image = :cover, status = :status, rejection_reason = :reason,
                           read_time_minutes = :readTime, published_at = :publishedAt, scheduled_at = :scheduledAt,
                           updated_at = :updatedAt
                    WHERE id = :id""").params(params).update();
            if (updated == 0) throw new IllegalStateException("No article " + id + " to update");
        }
        replaceTags(id, article.getTagIds());
        return article.toBuilder().id(id).build();
    }

    private void replaceTags(Long articleId, List<Long> tagIds) {
        if (tagIds.isEmpty()) {
            jdbc.sql("DELETE FROM article_tags WHERE article_id = :id").param("id", articleId).update();
            return;
        }
        Long[] tags = tagIds.toArray(Long[]::new);
        jdbc.sql("DELETE FROM article_tags WHERE article_id = :id AND tag_id <> ALL(:tags)")
                .param("id", articleId).param("tags", tags).update();
        jdbc.sql("INSERT INTO article_tags (article_id, tag_id) SELECT :id, t FROM unnest(:tags) AS t ON CONFLICT DO NOTHING")
                .param("id", articleId).param("tags", tags).update();
    }

    @Override
    public void delete(Long id) {
        jdbc.sql("DELETE FROM articles WHERE id = :id").param("id", id).update();
    }

    @Override
    public int publishDue(Instant now) {
        return jdbc.sql("""
                UPDATE articles SET status = 'PUBLISHED', rejection_reason = NULL, published_at = :now, scheduled_at = NULL,
                       updated_at = :now
                WHERE scheduled_at <= :now AND status IN ('DRAFT', 'PENDING')""").param("now", at(now)).update();
    }

    @Override
    public void incrementViews(Long articleId) {
        jdbc.sql("UPDATE articles SET view_count = view_count + 1 WHERE id = :id").param("id", articleId).update();
    }
}
