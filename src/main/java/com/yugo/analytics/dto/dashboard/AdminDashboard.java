package com.yugo.analytics.dto.dashboard;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class AdminDashboard {
    private final String role = "ADMIN";

    // Users
    private long totalUsers;
    private long totalPassengers;
    private long totalOperators;
    private long totalOrgs;

    // Trips
    private long activeTripsNow;
    private long tripsToday;
    private long tripsTotal;

    // Fare / Revenue
    private BigDecimal fareCollectedToday;
    private BigDecimal platformRevenueToday;
    private BigDecimal platformRevenueTotal;

    // Fleet
    private long totalVehicles;
    private long activeBusesOnline;

    // Routes
    private long totalRoutes;
    private long totalStops;

    // Wallet
    private BigDecimal totalWalletBalance;
    private BigDecimal totalTopupsToday;

    // Recent
    private List<TripSummary> recentTrips;
}
