package com.yugo.analytics.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

@FeignClient(name = "yugo-tracking", url = "${services.tracking}")
public interface TrackingServiceClient {

    /** Fleet status — returns list of bus state objects with last position + online flag. */
    @GetMapping("/api/v1/tracking/buses")
    List<Map<String, Object>> getActiveBuses();
}
