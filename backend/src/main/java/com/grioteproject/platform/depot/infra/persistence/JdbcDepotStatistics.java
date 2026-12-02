package com.grioteproject.platform.depot.infra.persistence;

import com.grioteproject.platform.depot.application.DepotStatistics;
import com.grioteproject.platform.shared.stats.TrendPeriod;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.grioteproject.platform.shared.persistence.JdbcValues.at;
import static com.grioteproject.platform.shared.persistence.JdbcValues.instant;
import static com.grioteproject.platform.shared.persistence.JdbcValues.longOrNull;

@Component
class JdbcDepotStatistics implements DepotStatistics {

    private static final RowMapper<DepotRank> DEPOT_RANK = (row, number) -> new DepotRank(row.getLong("id"),
            row.getString("title"), longOrNull(row, "category_id"), row.getLong("view_count"),
            row.getLong("download_count"), instant(row, "created_at"));

    private final JdbcClient jdbc;

    JdbcDepotStatistics(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public long totalDepots() {
        return jdbc.sql("SELECT count(*) FROM depots").query(Long.class).single();
    }

    @Override
    public long totalDocuments() {
        return jdbc.sql("SELECT count(*) FROM documents").query(Long.class).single();
    }

    @Override
    public Map<String, Long> creationsSince(TrendPeriod period, Instant since) {
        Map<String, Long> points = new LinkedHashMap<>();
        jdbc.sql("""
                SELECT to_char(created_at AT TIME ZONE 'UTC', :format) AS label, count(*) AS n
                FROM depots WHERE created_at >= :since GROUP BY label ORDER BY label""")
                .param("format", period.format()).param("since", at(since))
                .query(row -> { points.put(row.getString("label"), row.getLong("n")); });
        return points;
    }

    @Override
    public List<DepotRank> topViewed(int limit) {
        return jdbc.sql("""
                SELECT id, title, category_id, view_count, download_count, created_at FROM depots
                WHERE status = 'PUBLISHED' ORDER BY view_count DESC, id DESC LIMIT :limit""")
                .param("limit", limit).query(DEPOT_RANK).list();
    }

    @Override
    public List<DepotRank> topDownloaded(int limit) {
        return jdbc.sql("""
                SELECT id, title, category_id, view_count, download_count, created_at FROM depots
                WHERE status = 'PUBLISHED' ORDER BY download_count DESC, id DESC LIMIT :limit""")
                .param("limit", limit).query(DEPOT_RANK).list();
    }

    @Override
    public List<DocumentRank> topDownloadedDocuments(int limit) {
        // The depot's title comes with the document in the same table family: both belong to this module.
        return jdbc.sql("""
                SELECT d.id, d.filename, d.file_type, d.download_count, d.file_size, d.created_at, p.title AS depot_title
                FROM documents d JOIN depots p ON p.id = d.depot_id
                ORDER BY d.download_count DESC, d.id DESC LIMIT :limit""")
                .param("limit", limit)
                .query((row, number) -> new DocumentRank(row.getLong("id"), row.getString("filename"),
                        row.getString("file_type"), row.getLong("download_count"), row.getLong("file_size"),
                        row.getString("depot_title"), instant(row, "created_at"))).list();
    }

    @Override
    public Map<Long, Long> depotsByCategory() {
        Map<Long, Long> counts = new LinkedHashMap<>();
        jdbc.sql("SELECT category_id AS k, count(*) AS n FROM depots GROUP BY category_id ORDER BY n DESC, k NULLS LAST")
                .query(row -> { counts.put(longOrNull(row, "k"), row.getLong("n")); });
        return counts;
    }

    @Override
    public Map<Long, Long> depotsByTag() {
        Map<Long, Long> counts = new LinkedHashMap<>();
        jdbc.sql("SELECT tag_id AS k, count(*) AS n FROM depot_tags GROUP BY tag_id ORDER BY n DESC, k")
                .query(row -> { counts.put(row.getLong("k"), row.getLong("n")); });
        return counts;
    }

    @Override
    public Map<String, Long> depotsByStatus() {
        Map<String, Long> counts = new LinkedHashMap<>();
        jdbc.sql("SELECT status AS k, count(*) AS n FROM depots GROUP BY status ORDER BY n DESC, status")
                .query(row -> { counts.put(row.getString("k"), row.getLong("n")); });
        return counts;
    }

    @Override
    public Map<Long, String> titles(Collection<Long> depotIds) {
        Map<Long, String> titles = new HashMap<>();
        if (depotIds.isEmpty()) return titles;
        jdbc.sql("SELECT id, title FROM depots WHERE id = ANY(:ids)").param("ids", depotIds.toArray(Long[]::new))
                .query(row -> { titles.put(row.getLong("id"), row.getString("title")); });
        return titles;
    }
}
