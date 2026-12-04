package com.grioteproject.platform.analytics.application;

import com.grioteproject.platform.account.application.AccountStatistics;
import com.grioteproject.platform.depot.application.DepotStatistics;
import com.grioteproject.platform.depot.application.DepotStatistics.DepotRank;
import com.grioteproject.platform.depot.application.DepotStatistics.DocumentRank;
import com.grioteproject.platform.shared.stats.TrendPeriod;
import com.grioteproject.platform.taxonomy.application.TaxonomyService;
import com.grioteproject.platform.taxonomy.domain.model.Category;

import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class StatsServiceImpl implements StatsService {

    private static final String NO_CATEGORY = "Sans catégorie";
    private static final String UNKNOWN_CATEGORY = "N/A";
    private static final int MAX_DAYS = 3650;
    private static final int MAX_ROWS = 100;

    private final AccountStatistics accounts;
    private final DepotStatistics depots;
    private final TaxonomyService taxonomy;
    private final Clock clock;

    public StatsServiceImpl(AccountStatistics accounts, DepotStatistics depots, TaxonomyService taxonomy, Clock clock) {
        this.accounts = accounts;
        this.depots = depots;
        this.taxonomy = taxonomy;
        this.clock = clock;
    }

    @Override
    public long findTotalUsers() {
        return accounts.totalAccounts();
    }

    @Override
    public long findVerifiedUsers() {
        return accounts.verifiedAccounts();
    }

    @Override
    public long findTotalDepots() {
        return depots.totalDepots();
    }

    @Override
    public long findTotalDocuments() {
        return depots.totalDocuments();
    }

    @Override
    public List<TrendPoint> findRegistrationTrend(TrendPeriod period, int days) {
        return points(accounts.registrationsSince(period, clock.instant().minus(clamp(days, 30, MAX_DAYS), ChronoUnit.DAYS)));
    }

    @Override
    public List<TrendPoint> findDepotCreationTrend(TrendPeriod period, int days) {
        return points(depots.creationsSince(period, clock.instant().minus(clamp(days, 30, MAX_DAYS), ChronoUnit.DAYS)));
    }

    @Override
    public List<RankedDepot> listTopViewedDepots(int limit) {
        return ranked(depots.topViewed(clamp(limit, 10, MAX_ROWS)));
    }

    @Override
    public List<RankedDepot> listTopDownloadedDepots(int limit) {
        return ranked(depots.topDownloaded(clamp(limit, 10, MAX_ROWS)));
    }

    @Override
    public List<DocumentRank> listTopDownloadedDocuments(int limit) {
        return depots.topDownloadedDocuments(clamp(limit, 10, MAX_ROWS));
    }

    @Override
    public List<NamedCount> listDepotsByCategory() {
        Map<Long, Long> counts = depots.depotsByCategory();
        Map<Long, Category> categories = taxonomy.findCategories(counts.keySet().stream().filter(Objects::nonNull).toList());
        List<NamedCount> result = new ArrayList<>();
        counts.forEach((id, count) -> {
            if (id == null) {
                result.add(new NamedCount(null, NO_CATEGORY, count));
            } else if (categories.containsKey(id)) {
                result.add(new NamedCount(id, categories.get(id).getName(), count));
            }
        });
        return result;
    }

    @Override
    public List<NamedCount> listDepotsByTag() {
        Map<Long, Long> counts = depots.depotsByTag();
        return taxonomy.listTags().stream()
                .map(tag -> new NamedCount(tag.getId(), tag.getName(), counts.getOrDefault(tag.getId(), 0L)))
                .sorted(Comparator.comparingLong(NamedCount::count).reversed().thenComparing(NamedCount::name))
                .toList();
    }

    @Override
    public List<NamedCount> listDepotsByStatus() {
        return named(depots.depotsByStatus());
    }

    @Override
    public List<NamedCount> listUsersByRole() {
        return named(accounts.accountsByRole());
    }

    @Override
    public VerificationRate findVerificationRate() {
        long total = accounts.totalAccounts();
        long verified = accounts.verifiedAccounts();
        return new VerificationRate(total, verified, total == 0 ? 0 : (int) Math.round(verified * 100.0 / total));
    }

    @Override
    public PlatformDashboard findDashboard() {
        return new PlatformDashboard(findTotalUsers(), findTotalDepots(), findTotalDocuments(), listDepotsByCategory(),
                listDepotsByStatus(), listUsersByRole(), findVerificationRate(), listTopViewedDepots(5),
                listTopDownloadedDepots(5));
    }

    private static List<TrendPoint> points(Map<String, Long> counts) {
        return counts.entrySet().stream().map(entry -> new TrendPoint(entry.getKey(), entry.getValue())).toList();
    }

    private static List<NamedCount> named(Map<String, Long> counts) {
        return counts.entrySet().stream().map(entry -> new NamedCount(null, entry.getKey(), entry.getValue())).toList();
    }

    /** One query for the categories of the whole ranking. */
    private List<RankedDepot> ranked(List<DepotRank> ranking) {
        Map<Long, Category> categories = taxonomy.findCategories(
                ranking.stream().map(DepotRank::categoryId).filter(Objects::nonNull).collect(Collectors.toSet()));
        return ranking.stream().map(rank -> new RankedDepot(rank.id(), rank.title(), rank.viewCount(), rank.downloadCount(),
                rank.categoryId() == null || !categories.containsKey(rank.categoryId()) ? UNKNOWN_CATEGORY
                        : categories.get(rank.categoryId()).getName(), rank.createdAt())).toList();
    }

    private static int clamp(int value, int fallback, int max) {
        return value <= 0 ? fallback : Math.min(value, max);
    }
}
