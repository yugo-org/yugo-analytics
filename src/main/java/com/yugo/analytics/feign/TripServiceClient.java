package com.yugo.analytics.feign;

import com.yugo.analytics.dto.trip.TripDTO;
import com.yugo.common.dto.trip.vehicle.VehicleCreateDTO;
import com.yugo.common.dto.trip.vehicle.VehicleDTO;
import com.yugo.common.dto.trip.vehicle.VehicleTripResponse;
import com.yugo.common.enums.TripStatus;
import com.yugo.common.enums.vehicle.VehicleStatus;
import com.yugo.common.enums.vehicle.VehicleTripStatus;
import com.yugo.common.enums.vehicle.VehicleType;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@FeignClient(name = "yugo-trip", url = "${services.trip}")
public interface TripServiceClient {

    @GetMapping("/api/v1/trips")
    Page<TripDTO> getTrips(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("X-User-Role") String userRole,
            @RequestParam(required = false) UUID filterUserId,
            @RequestParam(required = false) UUID vehicleId,
            @RequestParam(required = false) TripStatus status,
            Pageable pageable
    );

    @GetMapping("/api/v1/vehicles/{id}")
    VehicleDTO getVehicle(@PathVariable UUID id);

    @GetMapping("/api/v1/vehicles")
    Page<VehicleDTO> getAllVehicles(
            @RequestParam(required = false) VehicleStatus status,
            @RequestParam(required = false) VehicleType vehicleType,
            @PageableDefault Pageable pageable
    );

    @PostMapping("/api/v1/vehicles")
    VehicleDTO createVehicle(@Valid @RequestBody VehicleCreateDTO dto);

    @DeleteMapping("/api/v1/vehicles/{id}")
    void deleteVehicle(@PathVariable String id);

    @GetMapping("/api/v1/vehicle-trips")
    Page<VehicleTripResponse> getVehicleTrips(
            @RequestParam(required = false) UUID vehicleId,
            @RequestParam(required = false) UUID operatorId,
            @RequestParam(required = false) VehicleTripStatus status,
            @PageableDefault Pageable pageable
    );
}
