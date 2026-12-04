package com.grioteproject.platform.analytics.domain.model;

/** Activity at one hour of one weekday (0 = Sunday), UTC. */
public record HeatCell(int dayOfWeek, int hourOfDay, long events) {
}
