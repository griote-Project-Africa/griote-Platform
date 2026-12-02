package com.grioteproject.platform.analytics.domain.model;

import java.util.Locale;

/** What happened. The lower-case name is what the events table keeps. */
public enum EventType {
    VIEW, DOWNLOAD, SIGNUP, LOGIN, UPLOAD, API_REQUEST;

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }
}
