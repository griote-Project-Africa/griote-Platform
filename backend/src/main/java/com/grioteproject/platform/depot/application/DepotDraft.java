package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.depot.domain.model.AcademicDetails;
import com.grioteproject.platform.shared.publication.ReviewStatus;

import java.util.List;

/**
 * What a member gives to create a depot. A depot always starts as a draft ({@code status} is kept only to
 * refuse anything else); missing {@code details} mean none given yet.
 */
public record DepotDraft(String title, String description, Long categoryId, List<Long> tagIds,
                         AcademicDetails details, ReviewStatus status) {

    public DepotDraft {
        if (details == null) details = AcademicDetails.none();
    }
}
