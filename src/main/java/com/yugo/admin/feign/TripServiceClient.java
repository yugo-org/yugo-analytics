package com.yugo.admin.feign;

import com.yugo.admin.dto.trip.TripDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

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



}

