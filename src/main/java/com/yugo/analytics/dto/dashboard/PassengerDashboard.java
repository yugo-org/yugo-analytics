package com.yugo.analytics.dto.dashboard;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class PassengerDashboard {
    private final String role = "PASSENGER";

    private BigDecimal walletBalance;
    private String currency;

    private long totalTrips;
    private long completedTrips;
    private BigDecimal totalSpent;

    private boolean hasActiveTrip;
    private TripSummary activeTrip;

    private List<TripSummary> recentTrips;
    private List<TransactionSummary> recentTransactions;
}
