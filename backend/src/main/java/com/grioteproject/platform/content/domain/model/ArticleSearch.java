package com.grioteproject.platform.content.domain.model;

import com.grioteproject.platform.shared.publication.ReviewStatus;

/**
 * Filters of the article list. {@code everything} lifts the visibility rule (admins); otherwise
 * only published articles and those written by {@code visibleTo} are returned.
 */
public record ArticleSearch(Long authorId, Long categoryId, ReviewStatus status, boolean everything, Long visibleTo,
                            ArticleKind kind) {
}
