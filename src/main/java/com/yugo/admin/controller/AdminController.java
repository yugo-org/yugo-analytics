package com.yugo.admin.controller;

import com.yugo.admin.dto.AdminDashboardResponse;
import com.yugo.admin.service.AdminAggregationService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminAggregationService aggregationService;

    @GetMapping("/dashboard")
    @Operation(summary = "Fetch Admin Dashboard")
    public AdminDashboardResponse getDashboard() {
        return aggregationService.getDashboard();
    }
}
