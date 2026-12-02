package com.grioteproject.platform.analytics.api.dto;

import com.grioteproject.platform.analytics.application.ErrorSummary;
import com.grioteproject.platform.analytics.application.OverviewKpis;
import com.grioteproject.platform.analytics.application.TopArticle;
import com.grioteproject.platform.analytics.application.TopDepot;
import com.grioteproject.platform.analytics.domain.model.CountryActivity;
import com.grioteproject.platform.analytics.domain.model.DayCount;
import com.grioteproject.platform.analytics.domain.model.Funnel;
import com.grioteproject.platform.analytics.domain.model.HeatCell;
import com.grioteproject.platform.analytics.domain.model.HourLatency;
import com.grioteproject.platform.analytics.domain.model.RequestFailure;
import com.grioteproject.platform.analytics.domain.port.AnalyticsCache;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.time.LocalDate;

/** The shapes of the activity dashboard, as the frontend reads them. */
public final class AnalyticsDtos {

    private AnalyticsDtos() {
    }

    public record Overview(long downloads24h, int downloads24hDelta, long activeUsers24h, long newSignups7d,
                           int newSignups7dDelta, long totalEvents7d, long errorsCount1h) {
        public static Overview of(OverviewKpis kpis) {
            return new Overview(kpis.downloads24h(), kpis.downloads24hDelta(), kpis.activeUsers24h(), kpis.newSignups7d(),
                    kpis.newSignups7dDelta(), kpis.totalEvents7d(), kpis.errorsCount1h());
        }
    }

    public record DayPoint(LocalDate day, long count) {
        public static DayPoint of(DayCount point) {
            return new DayPoint(point.day(), point.count());
        }
    }

    public record Country(@JsonProperty("country_code") String countryCode, @JsonProperty("total_events") long totalEvents,
                          @JsonProperty("unique_users") long uniqueUsers, @JsonProperty("unique_ips") long uniqueIps) {
        public static Country of(CountryActivity row) {
            return new Country(row.countryCode(), row.totalEvents(), row.uniqueAccounts(), row.uniqueIps());
        }
    }

    public record DepotRow(@JsonProperty("depot_id") Long depotId, String title,
                           @JsonProperty("download_count") long downloadCount,
                           @JsonProperty("unique_downloaders") long uniqueDownloaders) {
        public static DepotRow of(TopDepot row) {
            return new DepotRow(row.depotId(), row.title(), row.downloadCount(), row.uniqueDownloaders());
        }
    }

    public record ArticleRow(@JsonProperty("article_id") Long articleId, String title,
                             @JsonProperty("view_count") long viewCount) {
        public static ArticleRow of(TopArticle row) {
            return new ArticleRow(row.articleId(), row.title(), row.viewCount());
        }
    }

    public record Heat(@JsonProperty("day_of_week") int dayOfWeek, @JsonProperty("hour_of_day") int hourOfDay,
                       @JsonProperty("event_count") long eventCount) {
        public static Heat of(HeatCell cell) {
            return new Heat(cell.dayOfWeek(), cell.hourOfDay(), cell.events());
        }
    }

    public record Latency(Instant hour, double p50, double p95, double p99, @JsonProperty("request_count") long requestCount) {
        public static Latency of(HourLatency row) {
            return new Latency(row.hour(), row.p50(), row.p95(), row.p99(), row.requests());
        }
    }

    public record ErrorRate(long errors, @JsonProperty("http_errors") long httpErrors,
                            @JsonProperty("total_requests") long totalRequests, @JsonProperty("error_rate") double errorRate) {
        public static ErrorRate of(ErrorSummary summary) {
            return new ErrorRate(summary.errors(), summary.httpErrors(), summary.totalRequests(), summary.errorRate());
        }
    }

    /** The status and the duration are strings, as the interface has always typed them. */
    public record RecentError(@JsonProperty("created_at") Instant createdAt, String path, String method,
                              @JsonProperty("status_code") String statusCode, @JsonProperty("response_ms") String responseMs,
                              @JsonProperty("ip_address") String ipAddress, @JsonProperty("country_code") String countryCode) {
        public static RecentError of(RequestFailure failure) {
            return new RecentError(failure.at(), failure.path(), failure.method(), String.valueOf(failure.statusCode()),
                    failure.responseMs() == null ? null : String.valueOf(failure.responseMs()), failure.ip(), failure.countryCode());
        }
    }

    public record FunnelResponse(long signups, long logins, long uploaders, long downloaders) {
        public static FunnelResponse of(Funnel funnel) {
            return new FunnelResponse(funnel.signups(), funnel.logins(), funnel.uploaders(), funnel.downloaders());
        }
    }

    public record Flushed(String flushed) {
    }

    public record CacheStats(long hits, long misses, int keys, long ksize, long vsize) {
        public static CacheStats of(AnalyticsCache.Figures figures) {
            return new CacheStats(figures.hits(), figures.misses(), figures.keys(), figures.keyCharacters(), 0);
        }
    }
}
