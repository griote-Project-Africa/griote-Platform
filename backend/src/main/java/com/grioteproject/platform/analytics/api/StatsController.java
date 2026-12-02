package com.grioteproject.platform.analytics.api;

import com.grioteproject.platform.analytics.api.dto.StatsDtos.Categories;
import com.grioteproject.platform.analytics.api.dto.StatsDtos.Dashboard;
import com.grioteproject.platform.analytics.api.dto.StatsDtos.Roles;
import com.grioteproject.platform.analytics.api.dto.StatsDtos.Statuses;
import com.grioteproject.platform.analytics.api.dto.StatsDtos.Tags;
import com.grioteproject.platform.analytics.api.dto.StatsDtos.TopDepots;
import com.grioteproject.platform.analytics.api.dto.StatsDtos.TopDocuments;
import com.grioteproject.platform.analytics.api.dto.StatsDtos.TotalDepots;
import com.grioteproject.platform.analytics.api.dto.StatsDtos.TotalDocuments;
import com.grioteproject.platform.analytics.api.dto.StatsDtos.TotalUsers;
import com.grioteproject.platform.analytics.api.dto.StatsDtos.Trend;
import com.grioteproject.platform.analytics.api.dto.StatsDtos.Verification;
import com.grioteproject.platform.analytics.api.dto.StatsDtos.VerifiedUsers;
import com.grioteproject.platform.analytics.application.StatsService;
import com.grioteproject.platform.shared.stats.TrendPeriod;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * The platform figures of the back office. The four totals answer under the routes the interface
 * has used over time: {@code /api/stats}, {@code /api/users} and {@code /api/depots/stats}.
 */
@RestController
@PreAuthorize("hasRole('ADMIN')")
public class StatsController {

    private final StatsService stats;

    StatsController(StatsService stats) {
        this.stats = stats;
    }

    @GetMapping({"/api/stats/total-users", "/api/users/total-users"})
    public TotalUsers totalUsers() {
        return new TotalUsers(stats.findTotalUsers());
    }

    @GetMapping({"/api/stats/verified-users", "/api/users/verified-users"})
    public VerifiedUsers verifiedUsers() {
        return new VerifiedUsers(stats.findVerifiedUsers());
    }

    @GetMapping({"/api/stats/total-depots", "/api/users/total-depots", "/api/depots/stats/total-depots"})
    public TotalDepots totalDepots() {
        return new TotalDepots(stats.findTotalDepots());
    }

    @GetMapping({"/api/stats/total-documents", "/api/users/total-documents", "/api/depots/stats/total-documents"})
    public TotalDocuments totalDocuments() {
        return new TotalDocuments(stats.findTotalDocuments());
    }

    @GetMapping("/api/stats/users/registrations")
    public Trend registrations(@RequestParam(required = false) String period, @RequestParam(defaultValue = "0") int days) {
        return Trend.of(stats.findRegistrationTrend(TrendPeriod.parse(period), days));
    }

    @GetMapping("/api/stats/depots/creations")
    public Trend creations(@RequestParam(required = false) String period, @RequestParam(defaultValue = "0") int days) {
        return Trend.of(stats.findDepotCreationTrend(TrendPeriod.parse(period), days));
    }

    @GetMapping("/api/stats/depots/top-viewed")
    public TopDepots topViewed(@RequestParam(defaultValue = "0") int limit) {
        return TopDepots.of(stats.listTopViewedDepots(limit));
    }

    @GetMapping("/api/stats/depots/top-downloaded")
    public TopDepots topDownloaded(@RequestParam(defaultValue = "0") int limit) {
        return TopDepots.of(stats.listTopDownloadedDepots(limit));
    }

    @GetMapping("/api/stats/documents/top-downloaded")
    public TopDocuments topDocuments(@RequestParam(defaultValue = "0") int limit) {
        return TopDocuments.of(stats.listTopDownloadedDocuments(limit));
    }

    @GetMapping("/api/stats/depots/by-category")
    public Categories byCategory() {
        return Categories.of(stats.listDepotsByCategory());
    }

    @GetMapping("/api/stats/depots/by-tag")
    public Tags byTag() {
        return Tags.of(stats.listDepotsByTag());
    }

    @GetMapping("/api/stats/depots/by-status")
    public Statuses byStatus() {
        return Statuses.of(stats.listDepotsByStatus());
    }

    @GetMapping("/api/stats/users/by-role")
    public Roles byRole() {
        return Roles.of(stats.listUsersByRole());
    }

    @GetMapping("/api/stats/users/verification-rate")
    public Verification verificationRate() {
        return Verification.of(stats.findVerificationRate());
    }

    @GetMapping("/api/stats/dashboard")
    public Dashboard dashboard() {
        return Dashboard.of(stats.findDashboard());
    }
}
