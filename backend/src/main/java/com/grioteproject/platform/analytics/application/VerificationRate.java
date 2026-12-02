package com.grioteproject.platform.analytics.application;

/** {@code percent}: share of verified accounts, rounded to a whole number. */
public record VerificationRate(long totalUsers, long verifiedUsers, int percent) {
}
