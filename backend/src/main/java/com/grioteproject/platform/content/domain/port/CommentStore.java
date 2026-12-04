package com.grioteproject.platform.content.domain.port;

import com.grioteproject.platform.content.domain.model.Comment;
import com.grioteproject.platform.content.domain.model.ReportedComment;
import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;

import java.time.Instant;
import java.util.Optional;

public interface CommentStore {

    Comment save(Comment comment);

    Optional<Comment> findById(Long id);

    /** The comments of one article, oldest first, in one query. */
    Paged<Comment> findByArticle(Long articleId, PageQuery page);

    void delete(Long id);

    /** For the rate limit: what this account wrote since that instant. */
    long countByAuthorSince(Long authorId, Instant since);

    /** Records the report; the same reader reporting the same comment again changes nothing. */
    void report(Long commentId, Long reporterId, String reason);

    /** Comments with at least one report, the most reported first, in one query. */
    Paged<ReportedComment> findReported(PageQuery page);

    /** The back office judged the comment fine: its reports go. */
    void clearReports(Long commentId);
}
