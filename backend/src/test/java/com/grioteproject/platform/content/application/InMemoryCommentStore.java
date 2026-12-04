package com.grioteproject.platform.content.application;

import com.grioteproject.platform.content.domain.model.Comment;
import com.grioteproject.platform.content.domain.model.ReportedComment;
import com.grioteproject.platform.content.domain.port.CommentStore;
import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/** A CommentStore with the ordering and the one-report-per-reader rule of the database. */
public class InMemoryCommentStore implements CommentStore {

    private final Map<Long, Comment> comments = new LinkedHashMap<>();
    private final Map<Long, Map<Long, String>> reports = new LinkedHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    public int count() {
        return comments.size();
    }

    public int reportsOn(Long commentId) {
        return reports.getOrDefault(commentId, Map.of()).size();
    }

    @Override
    public Comment save(Comment comment) {
        Comment row = new Comment(ids.incrementAndGet(), comment.articleId(), comment.authorId(), comment.body(), comment.createdAt());
        comments.put(row.id(), row);
        return row;
    }

    @Override
    public Optional<Comment> findById(Long id) {
        return Optional.ofNullable(comments.get(id));
    }

    @Override
    public Paged<Comment> findByArticle(Long articleId, PageQuery page) {
        List<Comment> all = comments.values().stream().filter(c -> c.articleId().equals(articleId))
                .sorted(Comparator.comparing(Comment::createdAt).thenComparing(Comment::id)).toList();
        int from = Math.min(page.page() * page.size(), all.size());
        return new Paged<>(all.subList(from, Math.min(from + page.size(), all.size())), page.page(), page.size(), all.size());
    }

    @Override
    public void delete(Long id) {
        comments.remove(id);
        reports.remove(id);
    }

    @Override
    public long countByAuthorSince(Long authorId, Instant since) {
        return comments.values().stream().filter(c -> c.authorId().equals(authorId) && !c.createdAt().isBefore(since)).count();
    }

    @Override
    public void report(Long commentId, Long reporterId, String reason) {
        reports.computeIfAbsent(commentId, id -> new LinkedHashMap<>()).putIfAbsent(reporterId, reason);
    }

    @Override
    public Paged<ReportedComment> findReported(PageQuery page) {
        List<ReportedComment> all = reports.entrySet().stream().filter(e -> !e.getValue().isEmpty())
                .map(e -> new ReportedComment(comments.get(e.getKey()), e.getValue().size(),
                        e.getValue().values().stream().filter(r -> r != null).reduce((a, b) -> b).orElse(null)))
                .sorted(Comparator.comparingLong(ReportedComment::reports).reversed()
                        .thenComparing(r -> r.comment().id(), Comparator.reverseOrder())).toList();
        int from = Math.min(page.page() * page.size(), all.size());
        return new Paged<>(all.subList(from, Math.min(from + page.size(), all.size())), page.page(), page.size(), all.size());
    }

    @Override
    public void clearReports(Long commentId) {
        reports.remove(commentId);
    }
}
