package com.jobtracker.controller;

import com.jobtracker.dto.DashboardStats;
import com.jobtracker.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Aggregated stats with Redis caching (5 min TTL)")
public class DashboardController {

    private final DashboardService service;

    @GetMapping("/stats")
    @Operation(summary = "Get dashboard stats - cached in Redis for 5 minutes")
    public ResponseEntity<DashboardStats> getStats() {
        return ResponseEntity.ok(service.getStats());
    }
}