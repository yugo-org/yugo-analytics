package com.yugo.analytics.dto.dashboard;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class OperatorDashboard {
    private final String role = "OPERATOR";

    // Current shift
    private UUID activeVehicleTripId;
    private String shiftStatus;    // IN_PROGRESS | null
    private UUID assignedVehicleId;
    private String routeName;

    // Today stats
    private long passengersToday;
    private long activePassengersNow;
    private BigDecimal fareCollectedToday;

    // Lifetime
    private long totalTripsHandled;

    // Recent trips on their vehicle
    private List<TripSummary> recentPassengers;
}
