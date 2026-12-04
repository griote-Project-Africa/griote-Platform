package com.grioteproject.platform.content.infra.persistence;

import com.grioteproject.platform.content.application.ContentStatistics;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Component
class JdbcContentStatistics implements ContentStatistics {

    private final JdbcClient jdbc;

    JdbcContentStatistics(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Map<Long, String> articleTitles(Collection<Long> articleIds) {
        Map<Long, String> titles = new HashMap<>();
        if (articleIds.isEmpty()) return titles;
        jdbc.sql("SELECT id, title FROM articles WHERE id = ANY(:ids)").param("ids", articleIds.toArray(Long[]::new))
                .query(row -> { titles.put(row.getLong("id"), row.getString("title")); });
        return titles;
    }
}
