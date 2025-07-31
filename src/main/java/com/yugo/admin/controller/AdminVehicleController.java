package com.yugo.admin.controller;

import com.yugo.admin.feign.TripServiceClient;
import com.yugo.common.dto.trip.vehicle.VehicleCreateDTO;
import com.yugo.common.dto.trip.vehicle.VehicleDTO;
import com.yugo.common.dto.trip.vehicle.VehicleTripResponse;
import com.yugo.common.enums.vehicle.VehicleStatus;
import com.yugo.common.enums.vehicle.VehicleType;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/vehicles")
@RequiredArgsConstructor
public class AdminVehicleController {
    private final TripServiceClient tripServiceClient;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create Vehicle",
            description = "This endpoint allows administrators to create a new vehicle. The request body must contain the vehicle details."
    )
    public VehicleDTO createVehicle(@Valid @RequestBody VehicleCreateDTO dto) {
        return tripServiceClient.createVehicle(dto);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get Vehicle by ID",
            description = "This endpoint retrieves a vehicle's details by its unique ID."
    )
    public VehicleDTO getVehicle(@PathVariable UUID id) {
        return tripServiceClient.getVehicle(id);
    }

    @GetMapping
    @Operation(
            summary = "Get All Vehicles",
            description = "This endpoint retrieves all vehicles with optional filters for status and type."
    )
    @ResponseStatus(HttpStatus.OK)
    public Page<VehicleDTO> getAllVehicles(
            @RequestParam(required = false) VehicleStatus status,
            @RequestParam(required = false) VehicleType vehicleType,
            @PageableDefault Pageable pageable) {

        return tripServiceClient.getAllVehicles(status, vehicleType, pageable);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete Vehicle",
            description = "This endpoint allows administrators to delete a vehicle by its ID. The vehicle must not be in use."
    )
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVehicle(@PathVariable String id) {
        tripServiceClient.deleteVehicle(id);
    }


    @GetMapping("/trips/{vehicleId}/active")
    @Operation(
            summary = "Get Active Trip by Vehicle ID",
            description = "This endpoint retrieves the active trip for a specific vehicle by its ID. If no active trip exists, it returns no content."
    )
    public ResponseEntity<?> getActiveTrip(@PathVariable UUID vehicleId) {
        ResponseEntity<?> response = tripServiceClient.getActiveTrip(vehicleId);
        if (response.getBody() == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(response.getBody());

    }

    @GetMapping("/trips/{vehicleId}/all")
    @Operation(
            summary = "Get All Trips by Vehicle ID",
            description = "This endpoint retrieves all trips associated with a specific vehicle by its ID. If no trips are found, it returns no content."
    )
    public ResponseEntity<List<VehicleTripResponse>> getAllTripsByVehicleId(@PathVariable String vehicleId) {
        List<VehicleTripResponse> trips = tripServiceClient.getAllVehicleTripsByVehicleId(vehicleId);
        if (trips.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(trips);
    }

    @GetMapping("/trips/active")
    @Operation(
            summary = "Get All Active Vehicle Trips",
            description = "This endpoint retrieves all active trips across all vehicles. If no active trips are found, it returns no content."
    )
    public ResponseEntity<List<VehicleTripResponse>> getAllActiveTrips() {
        List<VehicleTripResponse> activeTrips = tripServiceClient.getAllActiveVehicleTrips();
        if (activeTrips.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(activeTrips);
    }

    @GetMapping("/trips")
    @Operation(
            summary = "Get All Trips",
            description = "This endpoint retrieves all trips across all vehicles. If no trips are found, it returns no content."
    )
    public ResponseEntity<List<VehicleTripResponse>> getAllTrips() {
        List<VehicleTripResponse> allTrips = tripServiceClient.getAllTrips();
        if (allTrips.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(allTrips);

    }


}
