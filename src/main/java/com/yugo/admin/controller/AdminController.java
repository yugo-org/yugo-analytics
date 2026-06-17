package com.yugo.admin.controller;

import com.yugo.admin.dto.AdminDashboardResponse;
import com.yugo.admin.service.AdminAggregationService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@io.swagger.v3.oas.annotations.tags.Tag(name = "Admin Dashboard", description = "Aggregated metrics across all Yugo services. Requires ADMIN role.")
public class AdminController {

    private final AdminAggregationService aggregationService;

    @GetMapping("/dashboard")
    @Operation(
        summary = "Get admin dashboard",
        description = "Returns aggregated stats: active trips, total users, wallet volume, route utilization. ADMIN only.",
        security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
    )
    public AdminDashboardResponse getDashboard() {
        return aggregationService.getDashboard();
    }
}
