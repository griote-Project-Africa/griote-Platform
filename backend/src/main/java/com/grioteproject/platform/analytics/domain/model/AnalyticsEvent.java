package com.grioteproject.platform.analytics.domain.model;

import java.util.Map;

/** One thing that happened, written once and never changed. {@code accountId} is null for a visitor. */
public record AnalyticsEvent(EventType type, EntityType entityType, Long entityId, Long accountId, Origin origin,
                             Map<String, Object> metadata) {

    public AnalyticsEvent {
        if (type == null) throw new IllegalArgumentException("An event has a type");
        if (origin == null) origin = Origin.unknown();
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }

    public static AnalyticsEvent of(EventType type, Long accountId, Origin origin) {
        return new AnalyticsEvent(type, null, null, accountId, origin, Map.of());
    }

    public AnalyticsEvent about(EntityType entity, Long id) {
        return new AnalyticsEvent(type, entity, id, accountId, origin, metadata);
    }

    public AnalyticsEvent with(Map<String, Object> details) {
        return new AnalyticsEvent(type, entityType, entityId, accountId, origin, details);
    }
}
