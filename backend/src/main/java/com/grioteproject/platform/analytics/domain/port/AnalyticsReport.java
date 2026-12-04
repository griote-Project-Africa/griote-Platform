package com.grioteproject.platform.analytics.domain.port;

import com.grioteproject.platform.analytics.domain.model.CountryActivity;
import com.grioteproject.platform.analytics.domain.model.DayCount;
import com.grioteproject.platform.analytics.domain.model.EntityCount;
import com.grioteproject.platform.analytics.domain.model.ErrorCounts;
import com.grioteproject.platform.analytics.domain.model.EventOverview;
import com.grioteproject.platform.analytics.domain.model.EventType;
import com.grioteproject.platform.analytics.domain.model.EntityType;
import com.grioteproject.platform.analytics.domain.model.Funnel;
import com.grioteproject.platform.analytics.domain.model.HeatCell;
import com.grioteproject.platform.analytics.domain.model.HourLatency;
import com.grioteproject.platform.analytics.domain.model.RequestFailure;

import java.time.Instant;
import java.util.List;

/** What the dashboards read from the events: every figure is computed by PostgreSQL, none is stored. */
public interface AnalyticsReport {

    /** The counts of the headline figures, as of {@code now}. */
    EventOverview overview(Instant now);

    /** Events per UTC day since the instant, oldest first; a null type counts every event. Days without one are absent. */
    List<DayCount> perDay(EventType type, Instant since);

    /** Where events came from, the busiest country first; events without a known country are left out. */
    List<CountryActivity> countries(Instant since, int limit);

    /** The contents with the most events of this kind since the instant, the most first. */
    List<EntityCount> topEntities(EventType type, EntityType entity, Instant since, int limit);

    /** Activity per weekday and hour since the instant; cells without an event are absent. */
    List<HeatCell> heatmap(Instant since);

    /** Response-time percentiles of API requests per hour since the instant, oldest first. */
    List<HourLatency> latency(Instant since);

    ErrorCounts errors(Instant since);

    /** API requests that ended with status 400 or more, the latest first. */
    List<RequestFailure> recentFailures(int limit);

    Funnel funnel(Instant since);
}
