package com.grioteproject.platform.content.application;

import com.grioteproject.platform.content.domain.model.ArticleKind;
import com.grioteproject.platform.shared.publication.ReviewStatus;

import java.util.List;

/** What the team gives to write an article. {@code status} is DRAFT, PENDING for a colleague's review, or PUBLISHED at once; {@code kind} may be left out. */
public record ArticleDraft(String title, String subtitle, String content, Long categoryId, List<Long> tagIds,
                           ReviewStatus status, ArticleKind kind) {
}
