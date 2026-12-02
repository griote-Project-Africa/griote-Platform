package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.shared.stats.TrendPeriod;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/** The figures the dashboards read about depots and their documents, each computed by one SQL query. */
public interface DepotStatistics {

    /** Depots of every status. */
    long totalDepots();

    long totalDocuments();

    /** New depots per period label, oldest first; periods without one are absent. */
    Map<String, Long> creationsSince(TrendPeriod period, Instant since);

    /** Published depots, the most viewed first. */
    List<DepotRank> topViewed(int limit);

    /** Published depots, the most downloaded first. */
    List<DepotRank> topDownloaded(int limit);

    List<DocumentRank> topDownloadedDocuments(int limit);

    /** Depots per category id, the biggest first; the null key counts those without a category. */
    Map<Long, Long> depotsByCategory();

    /** Depots per tag id, for the tags that have at least one. */
    Map<Long, Long> depotsByTag();

    /** Depots per status name, the biggest first. */
    Map<String, Long> depotsByStatus();

    /** Titles of these depots in one query; unknown ids are absent. */
    Map<Long, String> titles(Collection<Long> depotIds);

    record DepotRank(Long id, String title, Long categoryId, long viewCount, long downloadCount, Instant createdAt) {
    }

    record DocumentRank(Long id, String filename, String fileType, long downloadCount, long fileSize,
                        String depotTitle, Instant createdAt) {
    }
}
