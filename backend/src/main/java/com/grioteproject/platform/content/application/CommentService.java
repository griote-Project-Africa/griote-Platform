package com.grioteproject.platform.content.application;

import com.grioteproject.platform.shared.paging.PageQuery;
import com.grioteproject.platform.shared.paging.Paged;
import com.grioteproject.platform.shared.publication.Viewer;

public interface CommentService {

    /** A signed-in member comments a published article; too many comments in a short time is refused. */
    CommentView add(Long authorId, Long articleId, String body);

    /** The comments of a published article, oldest first; anything unpublished does not exist for readers. */
    Paged<CommentView> list(Long articleId, PageQuery page);

    /** Its author or an admin. */
    void delete(Viewer viewer, Long commentId);

    /** A reader flags a comment of someone else for the team; flagging twice changes nothing. */
    void report(Long reporterId, Long commentId, String reason);

    /** The flagged comments, most reported first: the moderation queue. */
    Paged<ReportedCommentView> listReported(PageQuery page);

    /** The team judged the comment fine: it stays and its reports go. */
    void dismissReports(Long commentId);
}
