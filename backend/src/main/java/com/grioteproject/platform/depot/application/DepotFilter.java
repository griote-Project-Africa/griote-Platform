package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.shared.publication.ReviewStatus;

/** What a depot list is narrowed to; what the viewer may see is decided by the service, not here. */
public record DepotFilter(ReviewStatus status, Long ownerId, Long categoryId) {

    public static DepotFilter none() {
        return new DepotFilter(null, null, null);
    }
}
