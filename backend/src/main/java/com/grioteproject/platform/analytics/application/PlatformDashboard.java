package com.grioteproject.platform.analytics.application;

import java.util.List;

/** Everything the back office home shows, gathered in one call. */
public record PlatformDashboard(long totalUsers, long totalDepots, long totalDocuments, List<NamedCount> categories,
                                List<NamedCount> statuses, List<NamedCount> roles, VerificationRate verification,
                                List<RankedDepot> topViewedDepots, List<RankedDepot> topDownloadedDepots) {
}
