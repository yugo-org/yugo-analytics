package com.yugo.analytics.dto.dashboard;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class VehicleStat {
    private UUID vehicleId;
    private String plateNumber;
    private long tripsToday;
    private long tripsTotal;
    private BigDecimal revenueTotal;
    private boolean activeNow;
}
