package com.grioteproject.platform.content.domain.model;

/** A published article was opened; {@code viewerId} is null for a visitor who is not signed in. */
public record ArticleViewed(Long articleId, Long viewerId) {
}
