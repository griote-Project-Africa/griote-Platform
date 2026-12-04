package com.grioteproject.platform.analytics.domain.model;

/** Raw counts behind the headline figures; the comparison with the period before is the service's. */
public record EventOverview(long downloadsLast24h, long downloadsPrevious24h, long activeAccountsLast24h,
                            long signupsLast7d, long signupsPrevious7d, long eventsLast7d, long serverErrorsLastHour) {
}
