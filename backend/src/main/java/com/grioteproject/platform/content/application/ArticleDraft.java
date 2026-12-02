package com.grioteproject.platform.content.application;

import com.grioteproject.platform.shared.publication.ReviewStatus;

import java.util.List;

/** What a member gives to write an article. {@code status} is DRAFT, or PENDING to send it to review at once. */
public record ArticleDraft(String title, String subtitle, String content, Long categoryId, List<Long> tagIds,
                           ReviewStatus status) {
}
