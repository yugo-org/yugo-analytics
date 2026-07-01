package com.yugo.analytics.dto.trend;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class TrendResponse {
    private String metric;        // TRIPS | REVENUE | TOPUPS | USERS
    private String granularity;   // HOUR | DAY | WEEK
    private List<DataPoint> data;
    private long totalCount;
}
