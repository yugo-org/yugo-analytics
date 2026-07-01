package com.yugo.analytics.dto.route;

import lombok.Data;

@Data
public class RouteDTO {
    private String name;
    private double baseFare;
    private double farePerKm;
}
