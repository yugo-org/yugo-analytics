package com.yugo.analytics.dto.dashboard;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class TransactionSummary {
    private UUID id;
    private String type;
    private BigDecimal amount;
    private String status;
    private Instant createdAt;
}
