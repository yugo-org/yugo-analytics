package com.yugo.admin.feign;


import com.yugo.admin.dto.route.*;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "yugo-route", url = "${services.route}")
public interface RouteServiceClient {
    @GetMapping("/api/routes")
    List<RouteResponse> getAllRoutes();

    @PostMapping("/api/routes")
    CreateRouteRequest createRoute(@RequestBody RouteDTO routeDTO);

    @GetMapping("/api/routes/{routeId}")
    RouteResponse getRouteById(@RequestBody UUID routeId);

    @PostMapping("/api/import/stops")
    ImportResult stopImport(@RequestBody String csvData);

    @PostMapping("/api/stops")
    StopDTO createStop(@Valid @RequestBody StopDTO stopDTO);

    @PostMapping("/api/routes/{routeId}/stops")
    RouteStopResponse addStopToRoute(@PathVariable UUID routeId,
                                       @Valid @RequestBody AddStopToRouteRequest request);

    @GetMapping("/api/routes/{routeId}/stops")
    List<RouteStopResponse> getRouteStops(@PathVariable UUID routeId);

    @DeleteMapping("/api/routes/{routeId}/stops/{stopId}")
    void removeStopFromRoute(@PathVariable UUID routeId, @PathVariable UUID stopId);



}
