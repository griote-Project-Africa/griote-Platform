package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.depot.domain.model.AcademicDetails;
import com.grioteproject.platform.shared.publication.ReviewStatus;

import java.util.List;

/**
 * What a member gives to create a depot. {@code status} is DRAFT, or PENDING to send it to review at once.
 * Missing {@code details} mean none given yet.
 */
public record DepotDraft(String title, String description, Long categoryId, List<Long> tagIds,
                         AcademicDetails details, ReviewStatus status) {

    public DepotDraft {
        if (details == null) details = AcademicDetails.none();
    }
}
