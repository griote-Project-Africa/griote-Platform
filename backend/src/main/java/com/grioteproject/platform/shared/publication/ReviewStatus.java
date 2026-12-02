package com.grioteproject.platform.shared.publication;

/** Where a depot or an article stands in its review. Only depots can be asked to complete their file. */
public enum ReviewStatus {
    DRAFT, PENDING, CHANGES_REQUESTED, PUBLISHED, REJECTED, ARCHIVED
}
