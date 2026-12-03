package com.grioteproject.platform.content.domain.port;

import com.grioteproject.platform.content.domain.model.Article;
import com.grioteproject.platform.content.domain.model.ArticleSearch;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ArticleStore {

    /** With its tag ids. */
    Optional<Article> findById(Long id);

    /** Newest first, each with its tag ids: two queries whatever the number of articles. */
    List<Article> search(ArticleSearch search);

    long count(ArticleSearch search);

    boolean slugTaken(String slug);

    /** Inserts an article without an id, updates one with an id, and replaces its tags. */
    Article save(Article article);

    void delete(Long id);

    /** Puts online, in one statement, every article whose publication date has come. Returns how many. */
    int publishDue(Instant now);

    /** Atomic: no read-modify-write, so two readers never lose a count. */
    void incrementViews(Long articleId);
}
