package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.depot.domain.model.AcademicDetails;

import java.util.List;

/**
 * A null field stays as it is; a given tag list replaces the current one. Of the {@code details}, only
 * the fields given replace the current ones.
 */
public record DepotChanges(String title, String description, Long categoryId, List<Long> tagIds,
                           AcademicDetails details) {

    public DepotChanges {
        if (details == null) details = AcademicDetails.none();
    }
}
