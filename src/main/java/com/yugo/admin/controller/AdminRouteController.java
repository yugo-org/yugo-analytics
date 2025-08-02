package com.yugo.admin.controller;

import com.yugo.admin.dto.route.*;
import com.yugo.admin.feign.RouteServiceClient;
import com.yugo.common.dto.route.*;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminRouteController {
    private final RouteServiceClient routeServiceClient;

    @GetMapping("/routes")
    @Operation(
            summary = "Fetch All Routes",
            description = "This endpoint retrieves all transport routes. It is intended for administrative purposes only."
    )
    List<RouteResponse> getAllRoutes() {
        List<RouteResponse> routes = routeServiceClient.getAllRoutes();
        if ( routes != null ) {
            return routes;
        } else {
            throw new RuntimeException("Failed to fetch routes");
        }
    }

    @PostMapping("/routes")
    @Operation(
            summary = "Create a New Route",
            description = "This endpoint allows the creation of a new transport route. It is intended for administrative purposes only."
    )
    RouteResponse createRoute(@Valid @RequestBody CreateRouteRequest createRouteRequest) {
        return routeServiceClient.createRoute(createRouteRequest);
    }

    @GetMapping("/routes/{routeId}")
    @Operation(
            summary = "Fetch Route by ID",
            description = "This endpoint retrieves a transport route by its ID. It is intended for administrative purposes only."
    )
    RouteResponse getRouteById(@RequestBody UUID routeId){
        return routeServiceClient.getRouteById(routeId);
    }

    @PostMapping("/import/stops")
    @Operation(
            summary = "Import Stops from CSV",
            description = "This endpoint allows the import of stops from a CSV file. It is intended for administrative purposes only."
    )
    ImportResult stopImport(@RequestBody String csvData){
        return routeServiceClient.stopImport(csvData);
    }

    @GetMapping("/stops")
    @Operation(
            summary = "Fetch All Stops",
            description = "This endpoint retrieves all transport stops. It is intended for administrative purposes only."
    )
    List<StopDTO> getAllStops() {
        return routeServiceClient.getAllStops();
    }

    @PostMapping("/stops")
    @Operation(
            summary = "Create a New Stop",
            description = "This endpoint allows the creation of a new stop. It is intended for administrative purposes only."
    )
    StopDTO createStop(@Valid @RequestBody StopDTO stopDTO){
        return routeServiceClient.createStop(stopDTO);
    }

    @GetMapping("/routes/with-stops")
    @Operation(
            summary = "Fetch All the outes with Stops",
            description = "This endpoint retrieves all transport routes along with their associated stops. " +
                    "It is intended for administrative purposes only."
    )
    List<RouteWithStopsResponse> getRoutesWithStops() {
        return routeServiceClient.getRoutesWithStops();
    }

    @PostMapping("/routes/{routeId}/stops")
    @Operation(
            summary = "Add Stop to Route",
            description = "Adds a stop to a specific route with a defined sequence. " +
                    "The stop will be added at the specified position in the route's stop list."
    )
    RouteStopResponse addStopToRoute(@PathVariable UUID routeId,
                                     @Valid @RequestBody AddStopToRouteRequest request){
        return routeServiceClient.addStopToRoute(routeId, request);

    }

    @GetMapping("/routes/{routeId}/stops")
    @Operation(
            summary = "Get Route Stops",
            description = "Retrieves all stops associated with a specific transport route in the order they appear on the route."
    )
    List<RouteStopResponse> getRouteStops(@PathVariable UUID routeId){
        return routeServiceClient.getRouteStops(routeId);
    }

    @DeleteMapping("/routes/{routeId}/stops/{stopId}")
    @Operation(
            summary = "Remove Stop from Route",
            description = "Removes a stop from a specific route. The stop will be removed from the route's stop list."
    )
    void removeStopFromRoute(@PathVariable UUID routeId, @PathVariable UUID stopId){
        routeServiceClient.removeStopFromRoute(routeId, stopId);
    }




}
