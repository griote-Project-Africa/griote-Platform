package com.grioteproject.platform.analytics.domain.port;

import com.grioteproject.platform.analytics.domain.model.AnalyticsEvent;

/** Where events are kept. They are only ever added. */
public interface AnalyticsEventStore {

    void append(AnalyticsEvent event);
}
