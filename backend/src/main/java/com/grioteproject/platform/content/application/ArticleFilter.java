package com.grioteproject.platform.content.application;

import com.grioteproject.platform.content.domain.model.ArticleKind;
import com.grioteproject.platform.shared.publication.ReviewStatus;

/** What an article list is narrowed to; what the viewer may see is decided by the service, not here. */
public record ArticleFilter(ReviewStatus status, Long authorId, Long categoryId, ArticleKind kind) {

    public static ArticleFilter none() {
        return new ArticleFilter(null, null, null, null);
    }
}
