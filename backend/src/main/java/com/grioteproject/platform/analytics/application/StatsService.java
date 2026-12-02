package com.grioteproject.platform.analytics.application;

import com.grioteproject.platform.depot.application.DepotStatistics.DocumentRank;
import com.grioteproject.platform.shared.stats.TrendPeriod;

import java.util.List;

/** The platform's own figures: how many accounts, depots and documents, and how they spread. */
public interface StatsService {

    long findTotalUsers();

    long findVerifiedUsers();

    long findTotalDepots();

    long findTotalDocuments();

    /** New accounts per period over the last {@code days} days. */
    List<TrendPoint> findRegistrationTrend(TrendPeriod period, int days);

    List<TrendPoint> findDepotCreationTrend(TrendPeriod period, int days);

    List<RankedDepot> listTopViewedDepots(int limit);

    List<RankedDepot> listTopDownloadedDepots(int limit);

    List<DocumentRank> listTopDownloadedDocuments(int limit);

    /** Depots per category, with "Sans catégorie" for those without one. */
    List<NamedCount> listDepotsByCategory();

    /** Every tag with how many depots carry it, the most used first, unused ones included. */
    List<NamedCount> listDepotsByTag();

    List<NamedCount> listDepotsByStatus();

    List<NamedCount> listUsersByRole();

    VerificationRate findVerificationRate();

    PlatformDashboard findDashboard();
}
