package com.grioteproject.platform.analytics.application;

import com.grioteproject.platform.account.application.AccountStatistics;
import com.grioteproject.platform.depot.application.DepotStatistics;
import com.grioteproject.platform.depot.application.DepotStatistics.DepotRank;
import com.grioteproject.platform.shared.stats.TrendPeriod;
import com.grioteproject.platform.taxonomy.application.CategoryChanges;
import com.grioteproject.platform.taxonomy.application.InMemoryCategoryStore;
import com.grioteproject.platform.taxonomy.application.InMemoryTagStore;
import com.grioteproject.platform.taxonomy.application.TaxonomyService;
import com.grioteproject.platform.taxonomy.application.TaxonomyServiceImpl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StatsServiceTest {

    private static final Instant NOW = Instant.parse("2026-06-01T10:00:00Z");

    private final AccountStatistics accounts = mock(AccountStatistics.class);
    private final DepotStatistics depots = mock(DepotStatistics.class);
    private final TaxonomyService taxonomy = new TaxonomyServiceImpl(new InMemoryCategoryStore(), new InMemoryTagStore());
    private final StatsService service = new StatsServiceImpl(accounts, depots, taxonomy, Clock.fixed(NOW, ZoneOffset.UTC));

    private Map<Long, Long> counts(Object... pairs) {
        Map<Long, Long> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) map.put((Long) pairs[i], (Long) pairs[i + 1]);
        return map;
    }

    @Test
    @DisplayName("the totals are the counts of accounts, verified accounts, depots and documents")
    void totals() {
        when(accounts.totalAccounts()).thenReturn(10L);
        when(accounts.verifiedAccounts()).thenReturn(7L);
        when(depots.totalDepots()).thenReturn(5L);
        when(depots.totalDocuments()).thenReturn(12L);

        assertThat(service.findTotalUsers()).isEqualTo(10);
        assertThat(service.findVerifiedUsers()).isEqualTo(7);
        assertThat(service.findTotalDepots()).isEqualTo(5);
        assertThat(service.findTotalDocuments()).isEqualTo(12);
    }

    @Test
    @DisplayName("a trend starts that many days ago, 30 when not asked, and keeps the order of the labels")
    void trends() {
        when(accounts.registrationsSince(TrendPeriod.WEEK, NOW.minus(Duration.ofDays(30))))
                .thenReturn(new LinkedHashMap<>(Map.of("2026-20", 2L)));
        when(depots.creationsSince(TrendPeriod.DAY, NOW.minus(Duration.ofDays(7)))).thenReturn(new LinkedHashMap<>(Map.of("2026-05-30", 1L)));

        assertThat(service.findRegistrationTrend(TrendPeriod.WEEK, 0)).containsExactly(new TrendPoint("2026-20", 2));
        assertThat(service.findDepotCreationTrend(TrendPeriod.DAY, 7)).containsExactly(new TrendPoint("2026-05-30", 1));
    }

    @Test
    @DisplayName("depots per category carry the category name, 'Sans catégorie' for none, and skip a category that no longer exists")
    void byCategory() {
        Long history = taxonomy.createCategory(new CategoryChanges("Histoire", null, null)).getId();
        when(depots.depotsByCategory()).thenReturn(counts(history, 4L, null, 2L, 999L, 1L));

        assertThat(service.listDepotsByCategory()).containsExactly(new NamedCount(history, "Histoire", 4),
                new NamedCount(null, "Sans catégorie", 2));
    }

    @Test
    @DisplayName("every tag is listed with its count, unused ones at zero, the most used first then by name")
    void byTag() {
        Long africa = taxonomy.createTag("Afrique").getId();
        Long culture = taxonomy.createTag("Culture").getId();
        Long art = taxonomy.createTag("Art").getId();
        when(depots.depotsByTag()).thenReturn(counts(culture, 3L, africa, 3L));

        assertThat(service.listDepotsByTag()).containsExactly(new NamedCount(africa, "Afrique", 3),
                new NamedCount(culture, "Culture", 3), new NamedCount(art, "Art", 0));
    }

    @Test
    @DisplayName("statuses and roles keep the order the statistics give them")
    void namedCounts() {
        when(depots.depotsByStatus()).thenReturn(new LinkedHashMap<>(Map.of("PUBLISHED", 3L)));
        when(accounts.accountsByRole()).thenReturn(new LinkedHashMap<>(Map.of("USER", 9L)));

        assertThat(service.listDepotsByStatus()).containsExactly(new NamedCount(null, "PUBLISHED", 3));
        assertThat(service.listUsersByRole()).containsExactly(new NamedCount(null, "USER", 9));
    }

    @Test
    @DisplayName("the verification rate is a rounded percentage, zero with no account")
    void verification() {
        when(accounts.totalAccounts()).thenReturn(3L, 0L);
        when(accounts.verifiedAccounts()).thenReturn(2L, 0L);

        assertThat(service.findVerificationRate()).isEqualTo(new VerificationRate(3, 2, 67));
        assertThat(service.findVerificationRate()).isEqualTo(new VerificationRate(0, 0, 0));
    }

    @Test
    @DisplayName("a ranking names the category of each depot, 'N/A' when it has none or it is gone, in one lookup")
    void rankings() {
        Long history = taxonomy.createCategory(new CategoryChanges("Histoire", null, null)).getId();
        Instant created = Instant.parse("2026-01-01T00:00:00Z");
        when(depots.topViewed(10)).thenReturn(List.of(new DepotRank(1L, "Un", history, 5, 2, created),
                new DepotRank(2L, "Deux", null, 3, 1, created), new DepotRank(3L, "Trois", 999L, 1, 0, created)));

        assertThat(service.listTopViewedDepots(0)).extracting(RankedDepot::category).containsExactly("Histoire", "N/A", "N/A");
        verify(depots).topViewed(10);
    }

    @Test
    @DisplayName("the dashboard gathers the totals, breakdowns, verification and the five best depots")
    void dashboard() {
        when(accounts.totalAccounts()).thenReturn(4L);
        when(accounts.verifiedAccounts()).thenReturn(1L);
        when(depots.totalDepots()).thenReturn(2L);
        when(depots.totalDocuments()).thenReturn(3L);
        when(depots.depotsByStatus()).thenReturn(new LinkedHashMap<>(Map.of("DRAFT", 2L)));
        when(accounts.accountsByRole()).thenReturn(new LinkedHashMap<>(Map.of("USER", 4L)));

        PlatformDashboard dashboard = service.findDashboard();

        assertThat(dashboard.totalUsers()).isEqualTo(4);
        assertThat(dashboard.totalDepots()).isEqualTo(2);
        assertThat(dashboard.totalDocuments()).isEqualTo(3);
        assertThat(dashboard.verification().percent()).isEqualTo(25);
        assertThat(dashboard.statuses()).hasSize(1);
        assertThat(dashboard.roles()).hasSize(1);
        verify(depots).topViewed(5);
        verify(depots).topDownloaded(5);
    }
}
