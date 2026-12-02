package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.shared.publication.ReviewStatus;

import java.util.List;

/** What a member gives to create a depot. {@code status} is DRAFT, or PENDING to send it to review at once. */
public record DepotDraft(String title, String description, Long categoryId, List<Long> tagIds, ReviewStatus status) {
}
