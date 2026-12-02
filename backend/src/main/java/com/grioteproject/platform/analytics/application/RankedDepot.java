package com.grioteproject.platform.analytics.application;

import java.time.Instant;

/** A depot of a ranking, with the name of its category ("N/A" when it has none). */
public record RankedDepot(Long id, String title, long viewCount, long downloadCount, String category, Instant createdAt) {
}
