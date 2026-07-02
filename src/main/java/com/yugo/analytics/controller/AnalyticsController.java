package com.yugo.analytics.controller;

import com.yugo.analytics.dto.trend.TrendResponse;
import com.yugo.analytics.service.AnalyticsAggregationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Role-aware dashboards and trend data for all user types.")
public class AnalyticsController {

    private final AnalyticsAggregationService aggregationService;

    /**
     * Single smart dashboard endpoint. Returns different data per role:
     *   ADMIN        → platform-wide totals, fleet, revenue, user stats
     *   ORG_OWNER/MANAGER → org fleet, revenue, vehicle breakdown
     *   OPERATOR     → shift info, passengers today, fare collected
     *   PASSENGER    → wallet balance, trip history, active trip
     */
    @GetMapping("/dashboard")
    @Operation(
        summary = "Dashboard",
        description = "Role-aware dashboard. ADMIN: platform stats. ORG_OWNER/ORG_MANAGER: org stats. OPERATOR: shift stats. PASSENGER: personal summary.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public Object getDashboard(
            Authentication auth,
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("X-User-Role") String role,
            @RequestHeader(value = "X-Org-ID", required = false) UUID orgId) {
        return aggregationService.getDashboard(userId, role, orgId);
    }

    /**
     * Trend time-series for charts and bar graphs.
     * ADMIN: platform-wide. ORG roles: org-scoped. PASSENGER: forbidden.
     * Metrics: TRIPS | REVENUE | TOPUPS
     * Granularity: HOUR | DAY | WEEK (default DAY)
     */
    @GetMapping("/trends")
    @Operation(
        summary = "Trend time-series",
        description = "Returns time-bucketed data for charts. ADMIN sees platform-wide. ORG roles see org-scoped. PASSENGER cannot access.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public TrendResponse getTrends(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("X-User-Role") String role,
            @Parameter(description = "TRIPS | REVENUE | TOPUPS") @RequestParam(defaultValue = "TRIPS") String metric,
            @Parameter(description = "HOUR | DAY | WEEK") @RequestParam(defaultValue = "DAY") String granularity,
            @Parameter(description = "Start date (yyyy-MM-dd or ISO-8601), default 7 days ago") @RequestParam(required = false) String from,
            @Parameter(description = "End date (yyyy-MM-dd or ISO-8601), default now") @RequestParam(required = false) String to) {

        if ("PASSENGER".equalsIgnoreCase(role)) {
            throw new org.springframework.security.access.AccessDeniedException("Not available for passengers");
        }
        Instant fromInstant = from != null ? parseDate(from) : null;
        Instant toInstant   = to   != null ? parseDate(to)   : null;
        return aggregationService.getTrends(metric, granularity, fromInstant, toInstant, userId, role);
    }

    /**
     * Route performance table — trips per route, avg fare.
     * ADMIN and ORG roles only.
     */
    @GetMapping("/routes")
    @Operation(
        summary = "Route performance",
        description = "Per-route trip count and average fare. ADMIN and ORG roles.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public Object getRouteStats(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("X-User-Role") String role) {
        if ("PASSENGER".equalsIgnoreCase(role) || "OPERATOR".equalsIgnoreCase(role)) {
            throw new org.springframework.security.access.AccessDeniedException("Not available for this role");
        }
        return aggregationService.getRouteStats(userId, role);
    }

    /**
     * Fleet status — all vehicles with active/idle status.
     * ADMIN and ORG roles only.
     */
    @GetMapping("/fleet")
    @Operation(
        summary = "Fleet status",
        description = "Vehicle fleet with active trip status and last GPS position. ADMIN and ORG roles.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public Object getFleetStatus(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("X-User-Role") String role) {
        if ("PASSENGER".equalsIgnoreCase(role) || "OPERATOR".equalsIgnoreCase(role)) {
            throw new org.springframework.security.access.AccessDeniedException("Not available for this role");
        }
        return aggregationService.getFleetStatus(userId, role);
    }

    private Instant parseDate(String s) {
        try {
            return Instant.parse(s);
        } catch (Exception e) {
            return LocalDate.parse(s).atStartOfDay(ZoneOffset.UTC).toInstant();
        }
    }
}
