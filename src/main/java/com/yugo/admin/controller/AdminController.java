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


    @GetMapping
    @Operation(
        summary = "Admin Endpoint",
        description = "This endpoint is for admin purposes only. It can be used to check if the admin service is running."
    )
    public String adminEndpoint() {
        return "Admin service is running!";
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Fetch Admin Dashboard")
    public AdminDashboardResponse getDashboard() {
        return aggregationService.getDashboard();
    }


}
