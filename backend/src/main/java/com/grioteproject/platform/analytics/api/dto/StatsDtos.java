package com.grioteproject.platform.analytics.api.dto;

import com.grioteproject.platform.analytics.application.NamedCount;
import com.grioteproject.platform.analytics.application.PlatformDashboard;
import com.grioteproject.platform.analytics.application.RankedDepot;
import com.grioteproject.platform.analytics.application.TrendPoint;
import com.grioteproject.platform.analytics.application.VerificationRate;
import com.grioteproject.platform.depot.application.DepotStatistics.DocumentRank;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/** The shapes of the platform figures, as the frontend reads them. */
public final class StatsDtos {

    private StatsDtos() {
    }

    public record TotalUsers(long totalUsers) {
    }

    public record VerifiedUsers(long verifiedUsers) {
    }

    public record TotalDepots(long totalDepots) {
    }

    public record TotalDocuments(long totalDocuments) {
    }

    public record Trend(List<Point> trend) {
        public record Point(String date, long count) {
        }

        public static Trend of(List<TrendPoint> points) {
            return new Trend(points.stream().map(point -> new Point(point.date(), point.count())).toList());
        }
    }

    public record DepotRanking(@JsonProperty("depot_id") Long depotId, String title,
                               @JsonProperty("view_count") long viewCount,
                               @JsonProperty("download_count") long downloadCount, String category,
                               @JsonProperty("created_at") Instant createdAt) {
        public static DepotRanking of(RankedDepot depot) {
            return new DepotRanking(depot.id(), depot.title(), depot.viewCount(), depot.downloadCount(), depot.category(),
                    depot.createdAt());
        }
    }

    public record TopDepots(List<DepotRanking> depots) {
        public static TopDepots of(List<RankedDepot> ranking) {
            return new TopDepots(ranking.stream().map(DepotRanking::of).toList());
        }
    }

    public record DocumentRanking(@JsonProperty("document_id") Long documentId, String filename,
                                  @JsonProperty("file_type") String fileType,
                                  @JsonProperty("download_count") long downloadCount,
                                  @JsonProperty("file_size") long fileSize, @JsonProperty("depot_title") String depotTitle,
                                  @JsonProperty("created_at") Instant createdAt) {
        public static DocumentRanking of(DocumentRank rank) {
            return new DocumentRanking(rank.id(), rank.filename(), rank.fileType(), rank.downloadCount(), rank.fileSize(),
                    rank.depotTitle(), rank.createdAt());
        }
    }

    public record TopDocuments(List<DocumentRanking> documents) {
        public static TopDocuments of(List<DocumentRank> ranking) {
            return new TopDocuments(ranking.stream().map(DocumentRanking::of).toList());
        }
    }

    public record CategoryCount(@JsonProperty("category_id") Long categoryId, String name, long count) {
        public static CategoryCount of(NamedCount row) {
            return new CategoryCount(row.id(), row.name(), row.count());
        }
    }

    public record Categories(List<CategoryCount> categories) {
        public static Categories of(List<NamedCount> rows) {
            return new Categories(rows.stream().map(CategoryCount::of).toList());
        }
    }

    public record TagCount(@JsonProperty("tag_id") Long tagId, String name, long count) {
    }

    public record Tags(List<TagCount> tags) {
        public static Tags of(List<NamedCount> rows) {
            return new Tags(rows.stream().map(row -> new TagCount(row.id(), row.name(), row.count())).toList());
        }
    }

    public record StatusCount(String status, long count) {
    }

    public record Statuses(List<StatusCount> statuses) {
        public static Statuses of(List<NamedCount> rows) {
            return new Statuses(rows.stream().map(row -> new StatusCount(row.name(), row.count())).toList());
        }
    }

    public record RoleCount(String role, long count) {
    }

    public record Roles(List<RoleCount> roles) {
        public static Roles of(List<NamedCount> rows) {
            return new Roles(rows.stream().map(row -> new RoleCount(row.name(), row.count())).toList());
        }
    }

    public record Verification(long totalUsers, long verifiedUsers, int verificationRate) {
        public static Verification of(VerificationRate rate) {
            return new Verification(rate.totalUsers(), rate.verifiedUsers(), rate.percent());
        }
    }

    public record Dashboard(long totalUsers, long totalDepots, long totalDocuments, List<CategoryCount> categories,
                            List<StatusCount> statuses, List<RoleCount> roles, int verificationRate, long verifiedUsers,
                            List<DepotRanking> topViewedDepots, List<DepotRanking> topDownloadedDepots) {
        public static Dashboard of(PlatformDashboard dashboard) {
            return new Dashboard(dashboard.totalUsers(), dashboard.totalDepots(), dashboard.totalDocuments(),
                    Categories.of(dashboard.categories()).categories(), Statuses.of(dashboard.statuses()).statuses(),
                    Roles.of(dashboard.roles()).roles(), dashboard.verification().percent(),
                    dashboard.verification().verifiedUsers(),
                    TopDepots.of(dashboard.topViewedDepots()).depots(), TopDepots.of(dashboard.topDownloadedDepots()).depots());
        }
    }
}
