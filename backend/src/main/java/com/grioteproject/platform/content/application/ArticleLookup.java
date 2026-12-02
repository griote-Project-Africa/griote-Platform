package com.grioteproject.platform.content.application;

import com.grioteproject.platform.content.domain.model.Article;
import com.grioteproject.platform.content.domain.port.ArticleStore;
import com.grioteproject.platform.shared.exception.ForbiddenException;
import com.grioteproject.platform.shared.exception.NotFoundException;
import com.grioteproject.platform.shared.publication.Viewer;

/** Loading an article for someone, with the rule that decides whether they may: written once for both services. */
final class ArticleLookup {

    private final ArticleStore articles;

    ArticleLookup(ArticleStore articles) {
        this.articles = articles;
    }

    Article required(Long id) {
        return articles.findById(id).orElseThrow(() -> new NotFoundException("Article", "id", id));
    }

    /** What an outsider may not see does not exist for them: not found, never forbidden. */
    Article visibleTo(Viewer viewer, Long id) {
        Article article = required(id);
        if (!viewer.canSee(article.getAuthorId(), article.getReview())) throw new NotFoundException("Article", "id", id);
        return article;
    }

    Article editableBy(Viewer viewer, Long id) {
        Article article = visibleTo(viewer, id);
        if (!viewer.canEdit(article.getAuthorId())) throw new ForbiddenException("Vous ne pouvez pas modifier cet article.");
        return article;
    }
}
