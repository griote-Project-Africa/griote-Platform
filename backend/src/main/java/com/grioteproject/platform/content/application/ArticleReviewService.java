package com.grioteproject.platform.content.application;

/** The review of an article: the author submits, an admin decides. */
public interface ArticleReviewService {

    /** Author only: a draft or rejected article goes to review. */
    ArticleView submit(Long requesterId, Long id);

    /** Publishes the article and tells its author. */
    ArticleView approve(Long id);

    /** Sends it back with a reason, and tells its author. */
    ArticleView reject(Long id, String reason);

    ArticleView archive(Long id);

    ArticleView unarchive(Long id);
}
