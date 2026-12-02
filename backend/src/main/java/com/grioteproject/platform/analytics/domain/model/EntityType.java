package com.grioteproject.platform.analytics.domain.model;

import java.util.Locale;

/** The kind of content an event is about. */
public enum EntityType {
    DEPOT, ARTICLE, ANNOUNCEMENT, DOCUMENT;

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }
}
