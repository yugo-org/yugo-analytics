package com.yugo.analytics.feign;

import com.yugo.common.dto.route.RouteResponse;
import com.yugo.common.dto.route.RouteStopResponse;
import com.yugo.common.dto.route.StopDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "yugo-route", url = "${services.route}")
public interface RouteServiceClient {

    @GetMapping("/api/v1/routes")
    Page<RouteResponse> getAllRoutes(@PageableDefault(size = 200) Pageable pageable);

    @GetMapping("/api/v1/routes/{routeId}")
    RouteResponse getRouteById(@PathVariable UUID routeId);

    @GetMapping("/api/v1/routes/{routeId}/stops")
    List<RouteStopResponse> getRouteStops(@PathVariable UUID routeId);

    @GetMapping("/api/v1/stops")
    Page<StopDTO> getAllStops(@PageableDefault(size = 1) Pageable pageable);
}
