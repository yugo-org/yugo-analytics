package com.yugo.admin.feign;

import com.yugo.admin.dto.trip.TripDTO;
import com.yugo.common.dto.trip.vehicle.VehicleCreateDTO;
import com.yugo.common.dto.trip.vehicle.VehicleDTO;
import com.yugo.common.dto.trip.vehicle.VehicleTripResponse;
import com.yugo.common.enums.vehicle.VehicleStatus;
import com.yugo.common.enums.vehicle.VehicleType;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "yugo-trip", url = "${services.trip}")
public interface TripServiceClient {
    @GetMapping("/api/trips")
    Page<TripDTO> getAllTrips(Pageable pageable);

    @GetMapping("/api/trips/active/all")
    List<TripDTO> getAllActiveTrips();

    @GetMapping("/api/trips/user")
    Page<TripDTO> getAllTripsByUserId(@RequestParam UUID userId, Pageable pageable);



    @GetMapping("/api/vehicles")
    VehicleDTO createVehicle(@Valid @RequestBody VehicleCreateDTO dto);

    @GetMapping("/api/vehicles/{id}")
    VehicleDTO getVehicle(@PathVariable UUID id);


    @GetMapping("/api/vehicles")
    Page<VehicleDTO> getAllVehicles(
            @RequestParam(required = false) VehicleStatus status,
            @RequestParam(required = false) VehicleType vehicleType,
            @PageableDefault Pageable pageable);

    @DeleteMapping("/api/vehicles/{id}")
    void deleteVehicle(@PathVariable String id);


    @GetMapping("/api/vehicle-trips/{vehicleId}/active")
    ResponseEntity<?> getActiveTrip(@PathVariable UUID vehicleId);


    @GetMapping("/api/vehicle-trips/{vehicleId}/all")
    List<VehicleTripResponse> getAllVehicleTripsByVehicleId(@PathVariable String vehicleId);

    @GetMapping("/api/vehicle-trip/active")
    List<VehicleTripResponse> getAllActiveVehicleTrips();

    @GetMapping("/api/vehicle-trips")
    List<VehicleTripResponse> getAllTrips();



}

