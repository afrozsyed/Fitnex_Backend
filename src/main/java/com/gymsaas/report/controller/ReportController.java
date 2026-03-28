package com.gymsaas.report.controller;

import com.gymsaas.common.response.ApiResponse;
import com.gymsaas.report.dto.DashboardReport;
import com.gymsaas.report.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Dashboard and analytics reports")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'STAFF')")
    @Operation(summary = "Get gym dashboard summary with key metrics")
    public ResponseEntity<ApiResponse<DashboardReport>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success(reportService.getDashboard()));
    }
}
