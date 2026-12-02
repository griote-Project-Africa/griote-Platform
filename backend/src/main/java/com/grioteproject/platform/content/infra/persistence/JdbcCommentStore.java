package com.grioteproject.platform.content.infra.persistence;

import com.grioteproject.platform.content.domain.model.Comment;
import com.grioteproject.platform.content.domain.model.ReportedComment;
import com.grioteproject.platform.content.domain.port.CommentStore;
import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.grioteproject.platform.shared.persistence.JdbcValues.at;
import static com.grioteproject.platform.shared.persistence.JdbcValues.instant;

@Component
class JdbcCommentStore implements CommentStore {

    private static final RowMapper<Comment> ROW = (row, number) -> new Comment(row.getLong("id"), row.getLong("article_id"),
            row.getLong("author_id"), row.getString("body"), instant(row, "created_at"));

    private final JdbcClient jdbc;

    JdbcCommentStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Comment save(Comment comment) {
        Long id = jdbc.sql("""
                        INSERT INTO article_comments (article_id, author_id, body, created_at)
                        VALUES (:articleId, :authorId, :body, :createdAt) RETURNING id""")
                .param("articleId", comment.articleId()).param("authorId", comment.authorId())
                .param("body", comment.body()).param("createdAt", at(comment.createdAt()))
                .query(Long.class).single();
        return new Comment(id, comment.articleId(), comment.authorId(), comment.body(), comment.createdAt());
    }

    @Override
    public Optional<Comment> findById(Long id) {
        return jdbc.sql("SELECT id, article_id, author_id, body, created_at FROM article_comments WHERE id = :id")
                .param("id", id).query(ROW).optional();
    }

    @Override
    public Paged<Comment> findByArticle(Long articleId, PageQuery page) {
        long total = jdbc.sql("SELECT count(*) FROM article_comments WHERE article_id = :articleId")
                .param("articleId", articleId).query(Long.class).single();
        List<Comment> items = jdbc.sql("""
                        SELECT id, article_id, author_id, body, created_at FROM article_comments
                        WHERE article_id = :articleId ORDER BY created_at, id LIMIT :limit OFFSET :offset""")
                .param("articleId", articleId).param("limit", page.size()).param("offset", (long) page.page() * page.size())
                .query(ROW).list();
        return new Paged<>(items, page.page(), page.size(), total);
    }

    @Override
    public void delete(Long id) {
        jdbc.sql("DELETE FROM article_comments WHERE id = :id").param("id", id).update();
    }

    @Override
    public long countByAuthorSince(Long authorId, Instant since) {
        return jdbc.sql("SELECT count(*) FROM article_comments WHERE author_id = :authorId AND created_at >= :since")
                .param("authorId", authorId).param("since", at(since)).query(Long.class).single();
    }

    @Override
    public void report(Long commentId, Long reporterId, String reason) {
        jdbc.sql("""
                        INSERT INTO article_comment_reports (comment_id, reporter_id, reason) VALUES (:commentId, :reporterId, :reason)
                        ON CONFLICT (comment_id, reporter_id) DO NOTHING""")
                .param("commentId", commentId).param("reporterId", reporterId).param("reason", reason).update();
    }

    @Override
    public Paged<ReportedComment> findReported(PageQuery page) {
        List<Long> total = new ArrayList<>();
        List<ReportedComment> items = jdbc.sql("""
                        SELECT c.id, c.article_id, c.author_id, c.body, c.created_at,
                               count(*) AS reports,
                               (array_agg(r.reason ORDER BY r.created_at DESC) FILTER (WHERE r.reason IS NOT NULL))[1] AS last_reason,
                               count(*) OVER () AS total_rows
                        FROM article_comments c JOIN article_comment_reports r ON r.comment_id = c.id
                        GROUP BY c.id ORDER BY count(*) DESC, max(r.created_at) DESC, c.id DESC
                        LIMIT :limit OFFSET :offset""")
                .param("limit", page.size()).param("offset", (long) page.page() * page.size())
                .query((row, number) -> {
                    total.add(row.getLong("total_rows"));
                    return new ReportedComment(ROW.mapRow(row, number), row.getLong("reports"), row.getString("last_reason"));
                }).list();
        long count = total.isEmpty() ? countReported() : total.get(0);
        return new Paged<>(items, page.page(), page.size(), count);
    }

    private long countReported() {
        return jdbc.sql("SELECT count(DISTINCT comment_id) FROM article_comment_reports").query(Long.class).single();
    }

    @Override
    public void clearReports(Long commentId) {
        jdbc.sql("DELETE FROM article_comment_reports WHERE comment_id = :commentId").param("commentId", commentId).update();
    }
}
