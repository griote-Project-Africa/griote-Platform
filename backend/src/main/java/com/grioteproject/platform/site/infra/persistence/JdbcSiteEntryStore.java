package com.grioteproject.platform.site.infra.persistence;

import com.grioteproject.platform.site.domain.model.SiteEntry;
import com.grioteproject.platform.site.domain.port.SiteEntryStore;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.grioteproject.platform.shared.persistence.JdbcValues.at;

@Component
class JdbcSiteEntryStore implements SiteEntryStore {

    private final JdbcClient jdbc;
    private final NamedParameterJdbcTemplate batches;

    JdbcSiteEntryStore(JdbcClient jdbc, NamedParameterJdbcTemplate batches) {
        this.jdbc = jdbc;
        this.batches = batches;
    }

    @Override
    public Map<String, String> findAll() {
        Map<String, String> values = new LinkedHashMap<>();
        jdbc.sql("SELECT entry_key, value FROM site_entries ORDER BY entry_key")
                .query(row -> {
                    values.put(row.getString("entry_key"), row.getString("value"));
                });
        return values;
    }

    @Override
    public void save(List<SiteEntry> entries, Long adminId, Instant now) {
        SqlParameterSource[] rows = entries.stream()
                .map(entry -> new MapSqlParameterSource()
                        .addValue("key", entry.key())
                        .addValue("value", entry.value())
                        .addValue("admin", adminId)
                        .addValue("now", at(now)))
                .toArray(SqlParameterSource[]::new);
        batches.batchUpdate("""
                INSERT INTO site_entries (entry_key, value, updated_by, updated_at)
                VALUES (:key, :value, :admin, :now)
                ON CONFLICT (entry_key) DO UPDATE
                SET value = EXCLUDED.value, updated_by = EXCLUDED.updated_by, updated_at = EXCLUDED.updated_at""", rows);
    }

    @Override
    public void delete(Collection<String> keys) {
        if (keys.isEmpty()) return;
        jdbc.sql("DELETE FROM site_entries WHERE entry_key IN (:keys)").param("keys", keys).update();
    }

    @Override
    public boolean mentions(String address) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM site_entries WHERE strpos(value, :address) > 0)")
                .param("address", address)
                .query(Boolean.class)
                .single();
    }
}
