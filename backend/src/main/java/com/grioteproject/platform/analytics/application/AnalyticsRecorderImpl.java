package com.grioteproject.platform.analytics.application;

import com.grioteproject.platform.analytics.domain.model.AnalyticsEvent;
import com.grioteproject.platform.analytics.domain.port.AnalyticsEventStore;

public class AnalyticsRecorderImpl implements AnalyticsRecorder {
    private final AnalyticsEventStore events;

    public AnalyticsRecorderImpl(AnalyticsEventStore events) {
        this.events = events;
    }

    @Override
    public void record(AnalyticsEvent event) {
        events.append(event);
    }
}
