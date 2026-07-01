package com.yugo.analytics.dto.dashboard;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class TripSummary {
    private UUID tripId;
    private String status;
    private BigDecimal fare;
    private Instant startedAt;
    private Instant completedAt;
    private UUID vehicleId;
}
