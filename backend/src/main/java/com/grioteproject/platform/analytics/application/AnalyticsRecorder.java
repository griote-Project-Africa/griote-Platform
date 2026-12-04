package com.grioteproject.platform.analytics.application;

import com.grioteproject.platform.analytics.domain.model.AnalyticsEvent;

/** Writes what happened. Called from event listeners, inside the transaction of the action it records. */
public interface AnalyticsRecorder {

    void record(AnalyticsEvent event);
}
