package com.grioteproject.platform.analytics.domain.model;

public record CountryActivity(String countryCode, long totalEvents, long uniqueAccounts, long uniqueIps) {
}
