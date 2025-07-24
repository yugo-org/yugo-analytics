package com.yugo.admin.controller;

import com.yugo.admin.dto.trip.TripDTO;
import com.yugo.admin.feign.TripServiceClient;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/trips")
@RequiredArgsConstructor
public class AdminTripController {

    private final TripServiceClient tripServiceClient;

    @GetMapping()
    @Operation(
            summary = "Fetch All Trips",
            description = "This endpoint retrieves all trips from the trip service. It is intended for administrative purposes only."
    )
    Page<TripDTO> getAllTrips(Pageable pageable){
        return tripServiceClient.getAllTrips(pageable);
    }

    @GetMapping("/active/all")
    @Operation(
            summary = "Fetch All Active Trips",
            description = "This endpoint retrieves all active trips from the trip service. It is intended for administrative purposes only."
    )
    List<TripDTO> getAllActiveTrips(){
        return tripServiceClient.getAllActiveTrips();
    }

    @GetMapping("/user")
    @Operation(
            summary = "Fetch All Trips by User ID",
            description = "This endpoint retrieves all trips for a specific user by their ID. It is intended for administrative purposes only."
    )
    Page<TripDTO> getAllTripsByUserId(@RequestParam UUID userId, Pageable pageable){
        return tripServiceClient.getAllTripsByUserId(userId, pageable);
    }


}
