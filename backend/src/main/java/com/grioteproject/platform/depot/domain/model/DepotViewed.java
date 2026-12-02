package com.grioteproject.platform.depot.domain.model;

/** A published depot was opened; {@code viewerId} is null for a visitor who is not signed in. */
public record DepotViewed(Long depotId, Long viewerId) {
}
