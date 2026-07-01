package com.yugo.analytics.dto.trend;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class DataPoint {
    private String label;      // "2026-06-30", "14:00", "Mon"
    private long count;        // trip count / user count
    private BigDecimal value;  // fare/revenue NPR (null for count-only metrics)
}
