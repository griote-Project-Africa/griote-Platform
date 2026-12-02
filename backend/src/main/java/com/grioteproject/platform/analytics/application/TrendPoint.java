package com.grioteproject.platform.analytics.application;

/** One point of a trend: the label of its day, week or month, and how many there were. */
public record TrendPoint(String date, long count) {
}
