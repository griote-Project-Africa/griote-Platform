package com.grioteproject.platform.analytics.application;

/** The headline figures. A delta is the change in percent against the period just before. */
public record OverviewKpis(long downloads24h, int downloads24hDelta, long activeUsers24h, long newSignups7d,
                           int newSignups7dDelta, long totalEvents7d, long errorsCount1h) {
}
