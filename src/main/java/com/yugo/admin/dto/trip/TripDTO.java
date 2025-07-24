package com.yugo.admin.dto.trip;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class TripDTO {
    private UUID tripId;
    private String status;
    private BigDecimal baseFare;
    private BigDecimal discountedFare;
    private Instant startedAt;
    private Instant completedAt;
}
