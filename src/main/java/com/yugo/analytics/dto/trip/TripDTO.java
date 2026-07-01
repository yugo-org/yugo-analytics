package com.yugo.analytics.dto.trip;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TripDTO {
    private UUID tripId;
    private UUID userId;
    private UUID vehicleId;
    private UUID routeId;
    private String status;
    private BigDecimal baseFare;
    private BigDecimal discountedFare;
    private Instant startedAt;
    private Instant completedAt;
}
