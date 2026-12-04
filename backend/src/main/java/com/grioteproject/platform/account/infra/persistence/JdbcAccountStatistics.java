package com.grioteproject.platform.account.infra.persistence;

import com.grioteproject.platform.account.application.AccountStatistics;
import com.grioteproject.platform.shared.stats.TrendPeriod;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.grioteproject.platform.shared.persistence.JdbcValues.at;

@Component
class JdbcAccountStatistics implements AccountStatistics {

    private final JdbcClient jdbc;

    JdbcAccountStatistics(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public long totalAccounts() {
        return jdbc.sql("SELECT count(*) FROM accounts").query(Long.class).single();
    }

    @Override
    public long verifiedAccounts() {
        return jdbc.sql("SELECT count(*) FROM accounts WHERE email_verified").query(Long.class).single();
    }

    @Override
    public Map<String, Long> accountsByRole() {
        Map<String, Long> counts = new LinkedHashMap<>();
        jdbc.sql("SELECT role AS k, count(*) AS n FROM accounts GROUP BY role ORDER BY n DESC, role")
                .query(row -> { counts.put(row.getString("k"), row.getLong("n")); });
        return counts;
    }

    @Override
    public Map<String, Long> registrationsSince(TrendPeriod period, Instant since) {
        Map<String, Long> points = new LinkedHashMap<>();
        jdbc.sql("""
                SELECT to_char(created_at AT TIME ZONE 'UTC', :format) AS label, count(*) AS n
                FROM accounts WHERE created_at >= :since GROUP BY label ORDER BY label""")
                .param("format", period.format()).param("since", at(since))
                .query(row -> { points.put(row.getString("label"), row.getLong("n")); });
        return points;
    }
}
