package com.grioteproject.platform.analytics.domain.model;

/** Distinct accounts that signed up, signed in, uploaded and downloaded over the period. */
public record Funnel(long signups, long logins, long uploaders, long downloaders) {
}
