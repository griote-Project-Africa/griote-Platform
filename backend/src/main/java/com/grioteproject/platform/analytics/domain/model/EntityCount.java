package com.grioteproject.platform.analytics.domain.model;

/** How many events concerned one piece of content, and how many different accounts caused them. */
public record EntityCount(Long entityId, long count, long uniqueAccounts) {
}
