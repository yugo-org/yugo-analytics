package com.yugo.admin.dto.route;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class AddStopToRouteRequest {
    @NotNull
    private UUID stopId;

    @NotNull
    private Integer sequence;

    @NotNull
    private Integer distanceFromStart;
}
