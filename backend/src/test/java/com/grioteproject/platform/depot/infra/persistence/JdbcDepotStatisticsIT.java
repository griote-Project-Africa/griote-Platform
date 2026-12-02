package com.grioteproject.platform.depot.infra.persistence;

import com.grioteproject.platform.account.domain.model.Account;
import com.grioteproject.platform.account.domain.port.AccountStore;
import com.grioteproject.platform.depot.application.DepotStatistics;
import com.grioteproject.platform.depot.application.DepotStatistics.DepotRank;
import com.grioteproject.platform.depot.domain.model.Depot;
import com.grioteproject.platform.depot.domain.model.DepotDocument;
import com.grioteproject.platform.depot.domain.port.DepotStore;
import com.grioteproject.platform.shared.publication.ReviewStatus;
import com.grioteproject.platform.shared.publication.Reviewed;
import com.grioteproject.platform.shared.stats.TrendPeriod;
import com.grioteproject.platform.support.PostgresIT;
import com.grioteproject.platform.taxonomy.domain.model.Category;
import com.grioteproject.platform.taxonomy.domain.model.Tag;
import com.grioteproject.platform.taxonomy.domain.port.CategoryStore;
import com.grioteproject.platform.taxonomy.domain.port.TagStore;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

@Transactional
class JdbcDepotStatisticsIT extends PostgresIT {

    @Autowired
    private DepotStatistics statistics;
    @Autowired
    private DepotStore depots;
    @Autowired
    private AccountStore accounts;
    @Autowired
    private CategoryStore categories;
    @Autowired
    private TagStore tags;

    private Long owner;

    private Depot depot(String title, ReviewStatus status, Long category, List<Long> tagIds, String createdAt) {
        if (owner == null) {
            owner = accounts.save(Account.builder().email("awa@example.com").passwordHash("x").firstName("A").lastName("B").build()).getId();
        }
        return depots.save(Depot.builder().ownerId(owner).categoryId(category).title(title).slug(title.toLowerCase().replace(' ', '-'))
                .review(new Reviewed(status, null, null)).tagIds(new ArrayList<>(tagIds)).createdAt(Instant.parse(createdAt)).build());
    }

    @Test
    @DisplayName("depots and documents are counted, and depots are grouped by status, category and tag")
    void counts() {
        Category history = categories.save(Category.builder().name("Histoire").slug("histoire").build());
        Long africa = tags.save(Tag.builder().name("Afrique").slug("afrique").build()).getId();
        Long culture = tags.save(Tag.builder().name("Culture").slug("culture").build()).getId();
        tags.save(Tag.builder().name("Inutilisé").slug("inutilise").build());
        Depot one = depot("Un", ReviewStatus.PUBLISHED, history.getId(), List.of(africa, culture), "2026-03-01T10:00:00Z");
        depot("Deux", ReviewStatus.PUBLISHED, history.getId(), List.of(africa), "2026-03-02T10:00:00Z");
        depot("Trois", ReviewStatus.DRAFT, null, List.of(), "2026-03-03T10:00:00Z");
        depots.addDocument(DepotDocument.builder().depotId(one.getId()).uploaderId(owner).storageKey("k").filename("a.pdf").build());

        assertThat(statistics.totalDepots()).isEqualTo(3);
        assertThat(statistics.totalDocuments()).isEqualTo(1);
        assertThat(statistics.depotsByStatus()).containsExactly(entry("PUBLISHED", 2L), entry("DRAFT", 1L));
        assertThat(statistics.depotsByCategory()).containsExactly(entry(history.getId(), 2L), entry(null, 1L));
        assertThat(statistics.depotsByTag()).containsExactly(entry(africa, 2L), entry(culture, 1L));
    }

    @Test
    @DisplayName("creations are grouped by period from the given instant, oldest first")
    void trend() {
        depot("Un", ReviewStatus.DRAFT, null, List.of(), "2026-02-10T10:00:00Z");
        depot("Deux", ReviewStatus.DRAFT, null, List.of(), "2026-03-02T10:00:00Z");
        depot("Trois", ReviewStatus.DRAFT, null, List.of(), "2026-03-02T11:00:00Z");

        assertThat(statistics.creationsSince(TrendPeriod.DAY, Instant.parse("2026-03-01T00:00:00Z"))).containsExactly(entry("2026-03-02", 2L));
        assertThat(statistics.creationsSince(TrendPeriod.MONTH, Instant.parse("2026-01-01T00:00:00Z")))
                .containsExactly(entry("2026-02", 1L), entry("2026-03", 2L));
    }

    @Test
    @DisplayName("the rankings keep published depots only, most viewed or downloaded first, and limit their size")
    void rankings() {
        Depot popular = depot("Populaire", ReviewStatus.PUBLISHED, null, List.of(), "2026-03-01T10:00:00Z");
        Depot quiet = depot("Discret", ReviewStatus.PUBLISHED, null, List.of(), "2026-03-02T10:00:00Z");
        Depot draft = depot("Brouillon", ReviewStatus.DRAFT, null, List.of(), "2026-03-03T10:00:00Z");
        DepotDocument doc = depots.addDocument(DepotDocument.builder().depotId(popular.getId()).uploaderId(owner)
                .storageKey("k").filename("a.pdf").fileType("application/pdf").fileSize(10L).build());
        for (int i = 0; i < 3; i++) depots.incrementViews(popular.getId());
        depots.incrementViews(quiet.getId());
        for (int i = 0; i < 9; i++) depots.incrementViews(draft.getId());
        depots.incrementDownloads(popular.getId(), doc.getId());
        depots.incrementDownloads(popular.getId(), doc.getId());

        List<DepotRank> viewed = statistics.topViewed(10);
        assertThat(viewed).extracting(DepotRank::title).containsExactly("Populaire", "Discret");
        assertThat(viewed.get(0).viewCount()).isEqualTo(3);
        assertThat(viewed.get(0).downloadCount()).isEqualTo(2);
        assertThat(statistics.topViewed(1)).hasSize(1);
        assertThat(statistics.topDownloaded(10)).extracting(DepotRank::title).first().isEqualTo("Populaire");
        assertThat(statistics.topDownloadedDocuments(10)).singleElement().satisfies(rank -> {
            assertThat(rank.filename()).isEqualTo("a.pdf");
            assertThat(rank.downloadCount()).isEqualTo(2);
            assertThat(rank.fileSize()).isEqualTo(10);
            assertThat(rank.depotTitle()).isEqualTo("Populaire");
        });
    }

    @Test
    @DisplayName("titles come back for the known ids only, in one query")
    void titles() {
        Depot one = depot("Un", ReviewStatus.DRAFT, null, List.of(), "2026-03-01T10:00:00Z");

        assertThat(statistics.titles(Set.of(one.getId(), 0L))).containsOnly(entry(one.getId(), "Un"));
        assertThat(statistics.titles(Set.of())).isEmpty();
    }
}
