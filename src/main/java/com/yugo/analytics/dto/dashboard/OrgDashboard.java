package com.yugo.analytics.dto.dashboard;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class OrgDashboard {
    private final String role = "ORG";

    // Fleet
    private long totalVehicles;
    private long activeVehiclesNow;

    // Trips
    private long tripsToday;
    private long tripsTotal;
    private long activePassengersNow;

    // Revenue — from platform ledger operator account
    private BigDecimal revenueToday;
    private BigDecimal revenueTotal;
    private BigDecimal commissionDeductedTotal;

    // Per-vehicle breakdown (top 10 by trips)
    private List<VehicleStat> vehicleStats;

    // Recent trips across org fleet
    private List<TripSummary> recentTrips;
}
